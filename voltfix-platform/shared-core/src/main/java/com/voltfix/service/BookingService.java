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
import org.springframework.context.ApplicationEventPublisher;
import com.voltfix.messaging.BookingCreatedEvent;

import java.math.BigDecimal;
import java.time.Year;
import java.util.UUID;
import java.util.List;
import java.util.Map;
import java.time.LocalDateTime;
import java.util.stream.Collectors;
import java.util.HashSet;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final BranchRepository branchRepository;
    private final RepairServiceRepository serviceRepository;
    private final UserAccountRepository userAccountRepository;
    private final HyderabadLocationService locationService;
    private final PricingService pricingService;
    private final ApplicationEventPublisher eventPublisher;

    public BookingService(BookingRepository bookingRepository,
                          BranchRepository branchRepository,
                          RepairServiceRepository serviceRepository,
                          UserAccountRepository userAccountRepository,
                          HyderabadLocationService locationService,
                          PricingService pricingService,
                          ApplicationEventPublisher eventPublisher) {
        this.bookingRepository = bookingRepository;
        this.branchRepository = branchRepository;
        this.serviceRepository = serviceRepository;
        this.userAccountRepository = userAccountRepository;
        this.locationService = locationService;
        this.pricingService = pricingService;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public Booking createBooking(BookingRequest request) {
        if (request.getVehicleType() == null) {
            throw new BusinessException("Select a power type and vehicle class.");
        }
        List<RepairService> requestedServices = serviceRepository.findByActiveTrueAndIdIn(request.getServiceIds());
        if (requestedServices.stream().anyMatch(service -> service.getVehicleType() != request.getVehicleType())) {
            throw new BusinessException("Selected repair services do not match the selected vehicle.");
        }
        EstimateRequest estReq = new EstimateRequest();
        estReq.setServiceIds(request.getServiceIds());
        estReq.setServiceMode(request.getServiceMode());
        estReq.setUrgencyLevel(request.getUrgencyLevel());
        estReq.setBranchId(request.getBranchId());
        estReq.setAreaName(request.getAreaName());
        estReq.setLatitude(request.getLatitude());
        estReq.setLongitude(request.getLongitude());

        EstimateResponse estimate = pricingService.calculateEstimate(estReq);
        if (!estimate.withinServiceRadius()) {
            throw new BusinessException("This location is outside the service area. Please contact the selected hub.");
        }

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

        Booking saved = bookingRepository.save(booking);
        eventPublisher.publishEvent(new BookingCreatedEvent(
                saved.getId(), saved.getBookingCode(), saved.getBranch().getId(),
                saved.getCustomerName(), saved.getCustomerPhone(), saved.getCustomerEmail(),
                saved.getCreatedAt()));
        return saved;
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

    private static final List<BookingStatus> NON_TRACKABLE_STATUSES =
            List.of(BookingStatus.PENDING, BookingStatus.COMPLETED, BookingStatus.CANCELLED);

    private boolean isTrackingAllowed(BookingStatus status) {
        return status != null && !NON_TRACKABLE_STATUSES.contains(status);
    }

    private void validateCoordinates(double latitude, double longitude) {
        if (!Double.isFinite(latitude) || !Double.isFinite(longitude)
                || latitude < -90 || latitude > 90 || longitude < -180 || longitude > 180) {
            throw new BusinessException("The location coordinates are invalid.");
        }
    }

    private void clearCustomerLocationFields(Booking booking) {
        booking.setCustomerTrackingLatitude(null);
        booking.setCustomerTrackingLongitude(null);
        booking.setCustomerTrackingUpdatedAt(null);
    }

    @Transactional
    public Booking updateCustomerTrackingLocation(String code, String phone, double latitude, double longitude) {
        validateCoordinates(latitude, longitude);
        Booking booking = trackBooking(code, phone);
        if (booking.getStatus() == BookingStatus.PENDING) {
            throw new BusinessException("Live location sharing starts after your booking is confirmed.");
        }
        if (booking.getStatus() == BookingStatus.COMPLETED || booking.getStatus() == BookingStatus.CANCELLED) {
            throw new BusinessException("Location sharing is closed for this booking.");
        }
        booking.setCustomerTrackingLatitude(latitude);
        booking.setCustomerTrackingLongitude(longitude);
        booking.setCustomerTrackingUpdatedAt(LocalDateTime.now());

        // For hub visits, geofence arrival advances the booking without requiring a manual refresh.
        if (booking.getServiceMode() == ServiceMode.BRANCH) {
            double distanceKm = distanceKm(latitude, longitude,
                    booking.getBranch().getLatitude(), booking.getBranch().getLongitude());
            if (distanceKm <= 0.15) {
                booking.setStatus(BookingStatus.IN_PROGRESS);
            } else if (booking.getStatus() == BookingStatus.CONFIRMED
                    || booking.getStatus() == BookingStatus.MECHANIC_ASSIGNED) {
                booking.setStatus(BookingStatus.EN_ROUTE);
            }
        }
        return bookingRepository.save(booking);
    }

    @Transactional
    public void clearCustomerTrackingLocation(String code, String phone) {
        Booking booking = trackBooking(code, phone);
        clearCustomerLocationFields(booking);
        bookingRepository.save(booking);
    }

    @Transactional
    public UserAccount updateMechanicLocation(UserAccount mechanic, double latitude, double longitude) {
        if (mechanic.getRole() != Role.MECHANIC || !mechanic.isActive() || mechanic.getBranch() == null) {
            throw new BusinessException("Only an active mechanic can share a location.");
        }
        validateCoordinates(latitude, longitude);
        if (!bookingRepository.existsByAssignedMechanicIdAndStatusNotIn(
                mechanic.getId(), NON_TRACKABLE_STATUSES)) {
            throw new BusinessException("Location sharing is available only while you have a confirmed active assigned job.");
        }
        mechanic.setMechanicLocation(latitude, longitude, LocalDateTime.now());
        return userAccountRepository.save(mechanic);
    }

    @Transactional
    public void clearMechanicLocation(UserAccount mechanic) {
        if (mechanic.getRole() != Role.MECHANIC) {
            throw new BusinessException("Only a mechanic can stop location sharing.");
        }
        mechanic.setMechanicLocation(null, null, null);
        userAccountRepository.save(mechanic);
    }

    public double distanceKm(double lat1, double lon1, double lat2, double lon2) {
        double earthRadiusKm = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return earthRadiusKm * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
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
        if (mechanic.getRole() == Role.MECHANIC && mechanic.isActive() && mechanic.getBranch() != null) {
            return bookingRepository.findByAssignedMechanicIdOrderByCreatedAtDesc(mechanic.getId());
        }
        return List.of();
    }

    public List<UserAccount> getAvailableMechanicsForBranch(Long branchId) {
        var busyMechanicIds = new HashSet<>(bookingRepository.findBusyMechanicIdsByBranchId(
                branchId, BookingStatus.COMPLETED, BookingStatus.CANCELLED));
        return userAccountRepository.findByRoleAndActiveTrueAndBranchIdOrderByFullNameAsc(Role.MECHANIC, branchId)
                .stream()
                .filter(mechanic -> !busyMechanicIds.contains(mechanic.getId()))
                .toList();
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
            if (!mechanic.isActive() || mechanic.getBranch() == null
                    || !mechanic.getBranch().getId().equals(booking.getBranch().getId())) {
                throw new BusinessException("Selected mechanic must be active and belong to this hub.");
            }
            ensureMechanicAvailable(mechanic, booking.getId());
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
        if (!isTrackingAllowed(booking.getStatus())) {
            clearCustomerLocationFields(booking);
        }
        Booking saved = bookingRepository.save(booking);
        clearMechanicLocationIfNoActiveJob(saved.getAssignedMechanic());
        return saved;
    }

    @Transactional
    public Booking updateByMechanic(Long bookingId, UserAccount mechanic, MechanicJobUpdateRequest req) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found."));

        if (mechanic.getRole() != Role.MECHANIC || !mechanic.isActive()
                || mechanic.getBranch() == null
                || !mechanic.getBranch().getId().equals(booking.getBranch().getId())) {
            throw new BusinessException("You can only manage jobs at your assigned hub.");
        }
        if (booking.getAssignedMechanic() == null) {
            throw new BusinessException("This job must be assigned to you by a hub manager before you can update it.");
        } else if (!booking.getAssignedMechanic().getId().equals(mechanic.getId())) {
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
        if (!isTrackingAllowed(booking.getStatus())) {
            clearCustomerLocationFields(booking);
        }
        Booking saved = bookingRepository.save(booking);
        clearMechanicLocationIfNoActiveJob(mechanic);
        return saved;
    }

    private void clearMechanicLocationIfNoActiveJob(UserAccount mechanic) {
        if (mechanic != null && mechanic.getRole() == Role.MECHANIC
                && !bookingRepository.existsByAssignedMechanicIdAndStatusNotIn(
                        mechanic.getId(), NON_TRACKABLE_STATUSES)) {
            mechanic.setMechanicLocation(null, null, null);
            userAccountRepository.save(mechanic);
        }
    }

    private void ensureMechanicAvailable(UserAccount mechanic, Long bookingId) {
        if (bookingRepository.existsByAssignedMechanicIdAndStatusNotInAndIdNot(
                mechanic.getId(), List.of(BookingStatus.COMPLETED, BookingStatus.CANCELLED), bookingId)) {
            throw new BusinessException("This mechanic already has an active task. They can be assigned again after it is completed or cancelled.");
        }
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
        return "VF-HYD-" + year + "-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
    }
}
