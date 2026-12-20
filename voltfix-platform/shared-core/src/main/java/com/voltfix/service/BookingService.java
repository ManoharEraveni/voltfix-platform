package com.voltfix.service;

import com.voltfix.dto.*;
import com.voltfix.entity.*;
import com.voltfix.exception.BusinessException;
import com.voltfix.exception.ResourceNotFoundException;
import com.voltfix.repository.BookingRepository;
import com.voltfix.repository.BranchRepository;
import com.voltfix.repository.RepairServiceRepository;
import com.voltfix.repository.UserAccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.Year;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class BookingService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final BookingRepository bookingRepository;
    private final BranchRepository branchRepository;
    private final RepairServiceRepository serviceRepository;
    private final UserAccountRepository userAccountRepository;
    private final HyderabadLocationService locationService;
    private final PricingService pricingService;

    public BookingService(BookingRepository bookingRepository,
                          BranchRepository branchRepository,
                          RepairServiceRepository serviceRepository,
                          UserAccountRepository userAccountRepository,
                          HyderabadLocationService locationService,
                          PricingService pricingService) {
        this.bookingRepository = bookingRepository;
        this.branchRepository = branchRepository;
        this.serviceRepository = serviceRepository;
        this.userAccountRepository = userAccountRepository;
        this.locationService = locationService;
        this.pricingService = pricingService;
    }

    @Transactional
    public Booking createBooking(BookingRequest request) {
        EstimateRequest estReq = new EstimateRequest();
        estReq.setServiceIds(request.getServiceIds());
        estReq.setServiceMode(request.getServiceMode());
        estReq.setUrgencyLevel(request.getUrgencyLevel());
        estReq.setBranchId(request.getBranchId());
        estReq.setAreaName(request.getAreaName());
        estReq.setLatitude(request.getLatitude());
        estReq.setLongitude(request.getLongitude());

        EstimateResponse estimate = pricingService.calculateEstimate(estReq);

        Branch branch = branchRepository.findById(estimate.branchId())
                .orElseThrow(() -> new ResourceNotFoundException("Hub not found."));

        Map<Long, RepairService> serviceMap = serviceRepository.findByActiveTrueAndIdIn(request.getServiceIds())
                .stream()
                .collect(Collectors.toMap(RepairService::getId, s -> s));

        double[] coords = locationService.resolveCoordinates(
                request.getAreaName(), request.getLatitude(), request.getLongitude());

        Booking booking = new Booking();
        booking.setBookingCode(generateBookingCode());
        booking.setCustomerName(request.getCustomerName().trim());
        booking.setCustomerPhone(request.getCustomerPhone().trim());
        booking.setCustomerEmail(request.getCustomerEmail() != null ? request.getCustomerEmail().trim() : null);
        booking.setVehicleType(request.getVehicleType());
        booking.setVehicleBrandModel(request.getVehicleBrandModel().trim());
        booking.setRegistrationNumber(request.getRegistrationNumber() != null
                ? request.getRegistrationNumber().trim().toUpperCase() : null);
        booking.setServiceMode(request.getServiceMode());
        booking.setUrgencyLevel(request.getUrgencyLevel());
        booking.setAreaName(request.getAreaName().trim());
        booking.setAddressLine(request.getAddressLine().trim());
        booking.setLandmark(request.getLandmark() != null ? request.getLandmark().trim() : null);
        booking.setLatitude(coords[0]);
        booking.setLongitude(coords[1]);
        booking.setDistanceKm(estimate.distanceKm());
        booking.setPreferredDate(request.getPreferredDate());
        booking.setPreferredSlot(request.getPreferredSlot());
        booking.setIssueNotes(request.getIssueNotes() != null ? request.getIssueNotes().trim() : null);
        booking.setBranch(branch);

        // Save itemized snapshot using the HUB's effective rate
        for (EstimateResponse.ServiceLineItem line : estimate.services()) {
            RepairService svc = serviceMap.get(line.id());
            if (svc != null) {
                booking.addItem(new BookingItem(svc, line.price()));
            }
        }

        booking.setServiceSubtotal(estimate.serviceSubtotal());
        booking.setDoorstepCharge(estimate.doorstepCharge());
        booking.setExpressCharge(estimate.expressCharge());
        booking.setExtraPartsCharge(BigDecimal.ZERO);
        booking.setGstAmount(estimate.gstAmount());
        booking.setTotalAmount(estimate.totalAmount());
        booking.setStatus(BookingStatus.PENDING);
        booking.setPaymentStatus(PaymentStatus.PENDING);

        return bookingRepository.save(booking);
    }

    public Booking getByCode(String code) {
        return bookingRepository.findByBookingCodeIgnoreCase(code.trim())
                .orElseThrow(() -> new ResourceNotFoundException("No booking found for code: " + code));
    }

    public Booking trackBooking(String code, String phone) {
        return bookingRepository.findByBookingCodeIgnoreCaseAndCustomerPhone(code.trim(), phone.trim())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No booking matched that Booking Code and Mobile Number. Please verify both details."));
    }

    public List<Booking> getAllBookings(BookingStatus status, Long branchId) {
        if (branchId != null && status != null) {
            return bookingRepository.findByBranchIdOrderByCreatedAtDesc(branchId).stream()
                    .filter(b -> b.getStatus() == status)
                    .toList();
        }
        if (status != null) {
            return bookingRepository.findByStatusOrderByCreatedAtDesc(status);
        }
        if (branchId != null) {
            return bookingRepository.findByBranchIdOrderByCreatedAtDesc(branchId);
        }
        return bookingRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<Booking> getBookingsForMechanic(UserAccount mechanic) {
        if (mechanic.getBranch() != null) {
            return bookingRepository.findByAssignedMechanicIdOrBranchIdOrderByCreatedAtDesc(
                    mechanic.getId(), mechanic.getBranch().getId());
        }
        return bookingRepository.findByAssignedMechanicIdOrderByCreatedAtDesc(mechanic.getId());
    }

    @Transactional
    public Booking assignMechanic(Long bookingId, Long mechanicId, BookingStatus status, PaymentStatus paymentStatus, Long requiredBranchId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found."));

        if (requiredBranchId != null && !booking.getBranch().getId().equals(requiredBranchId)) {
            throw new BusinessException("You can only manage bookings belonging to your own hub.");
        }

        if (mechanicId != null) {
            UserAccount mechanic = userAccountRepository.findById(mechanicId)
                    .filter(u -> u.getRole() == Role.MECHANIC)
                    .orElseThrow(() -> new BusinessException("Selected user is not a valid mechanic."));
            booking.setAssignedMechanic(mechanic);
            if (booking.getStatus() == BookingStatus.PENDING || booking.getStatus() == BookingStatus.CONFIRMED) {
                booking.setStatus(BookingStatus.MECHANIC_ASSIGNED);
            }
        }
        if (status != null) {
            booking.setStatus(status);
        }
        if (paymentStatus != null) {
            booking.setPaymentStatus(paymentStatus);
        }
        return bookingRepository.save(booking);
    }

    @Transactional
    public Booking updateByMechanic(Long bookingId, UserAccount mechanic, MechanicJobUpdateRequest req) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found."));

        if (booking.getAssignedMechanic() == null) {
            booking.setAssignedMechanic(mechanic);
        } else if (!booking.getAssignedMechanic().getId().equals(mechanic.getId()) && mechanic.getRole() == Role.MECHANIC) {
            throw new BusinessException("This job is assigned to another mechanic.");
        }

        if (req.getStatus() != null) {
            booking.setStatus(req.getStatus());
        }
        if (req.getPaymentStatus() != null) {
            booking.setPaymentStatus(req.getPaymentStatus());
        }
        if (req.getExtraPartsCharge() != null) {
            booking.setExtraPartsCharge(req.getExtraPartsCharge());
            pricingService.recalculateBookingTotals(booking);
        }
        if (req.getMechanicNotes() != null) {
            booking.setMechanicNotes(req.getMechanicNotes().trim());
        }
        return bookingRepository.save(booking);
    }

    public DashboardStatsDto getDashboardStats() {
        long total = bookingRepository.count();
        long pending = bookingRepository.countByStatus(BookingStatus.PENDING);
        long completed = bookingRepository.countByStatus(BookingStatus.COMPLETED);
        long cancelled = bookingRepository.countByStatus(BookingStatus.CANCELLED);
        long active = Math.max(0, total - completed - cancelled);
        long activeBranches = branchRepository.findByActiveTrueOrderByNameAsc().size();
        long activeMechanics = userAccountRepository.countByRoleAndActiveTrue(Role.MECHANIC);
        BigDecimal completedRevenue = bookingRepository.sumTotalByStatus(BookingStatus.COMPLETED);
        BigDecimal projectedRevenue = bookingRepository.sumAllActiveRevenue();

        return new DashboardStatsDto(total, pending, active, completed,
                activeBranches, activeMechanics, completedRevenue, projectedRevenue);
    }

    public DashboardStatsDto getHubDashboardStats(Long branchId) {
        List<Booking> hubBookings = bookingRepository.findByBranchIdOrderByCreatedAtDesc(branchId);
        long total = hubBookings.size();
        long pending = hubBookings.stream().filter(b -> b.getStatus() == BookingStatus.PENDING).count();
        long completed = hubBookings.stream().filter(b -> b.getStatus() == BookingStatus.COMPLETED).count();
        long cancelled = hubBookings.stream().filter(b -> b.getStatus() == BookingStatus.CANCELLED).count();
        long active = Math.max(0, total - completed - cancelled);
        long mechanics = userAccountRepository.findByRoleAndActiveTrueAndBranchIdOrderByFullNameAsc(Role.MECHANIC, branchId).size();

        BigDecimal completedRev = hubBookings.stream()
                .filter(b -> b.getStatus() == BookingStatus.COMPLETED)
                .map(Booking::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal projectedRev = hubBookings.stream()
                .filter(b -> b.getStatus() != BookingStatus.CANCELLED)
                .map(Booking::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new DashboardStatsDto(total, pending, active, completed, 1, mechanics, completedRev, projectedRev);
    }

    private String generateBookingCode() {
        int year = Year.now().getValue();
        for (int attempt = 0; attempt < 20; attempt++) {
            int num = 1000 + RANDOM.nextInt(9000);
            String candidate = "VF-HYD-" + year + "-" + num;
            if (bookingRepository.findByBookingCodeIgnoreCase(candidate).isEmpty()) {
                return candidate;
            }
        }
        return "VF-HYD-" + year + "-" + (System.currentTimeMillis() % 100000);
    }
}
