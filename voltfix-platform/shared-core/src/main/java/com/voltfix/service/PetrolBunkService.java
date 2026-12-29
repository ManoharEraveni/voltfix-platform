package com.voltfix.service;

import com.voltfix.dto.FuelEmergencyCreateRequest;
import com.voltfix.dto.FuelEmergencyStatusRequest;
import com.voltfix.dto.FuelEmergencyView;
import com.voltfix.dto.PetrolBunkCreateRequest;
import com.voltfix.dto.PetrolBunkMemberRequest;
import com.voltfix.entity.*;
import com.voltfix.exception.BusinessException;
import com.voltfix.exception.ResourceNotFoundException;
import com.voltfix.repository.FuelEmergencyRequestRepository;
import com.voltfix.repository.PetrolBunkRepository;
import com.voltfix.repository.UserAccountRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;
import java.util.List;
import java.util.UUID;

@Service
public class PetrolBunkService {
    private final PetrolBunkRepository bunkRepository;
    private final FuelEmergencyRequestRepository requestRepository;
    private final UserAccountRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final HyderabadLocationService locationService;

    public PetrolBunkService(PetrolBunkRepository bunkRepository,
                             FuelEmergencyRequestRepository requestRepository,
                             UserAccountRepository userRepository,
                             PasswordEncoder passwordEncoder,
                             HyderabadLocationService locationService) {
        this.bunkRepository = bunkRepository;
        this.requestRepository = requestRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.locationService = locationService;
    }

    public List<PetrolBunk> getAllBunks() {
        return bunkRepository.findAll();
    }

    public List<UserAccount> getMembers(Long bunkId) {
        return userRepository.findByRoleAndPetrolBunkIdOrderByFullNameAsc(Role.PETROL_BUNK_MEMBER, bunkId);
    }

    @Transactional
    public PetrolBunk createBunk(PetrolBunkCreateRequest request) {
        String email = request.memberEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new BusinessException("An account with this email already exists.");
        }
        PetrolBunk bunk = new PetrolBunk(request.name().trim(), request.address().trim(), request.area().trim(),
                request.pincode().trim(), request.phone().trim(), request.latitude(), request.longitude());
        bunk = bunkRepository.save(bunk);
        createMember(bunk, new PetrolBunkMemberRequest(request.memberName(), email,
                request.memberPhone().trim(), request.memberPassword()));
        return bunk;
    }

    @Transactional
    public UserAccount addMember(Long bunkId, PetrolBunkMemberRequest request) {
        PetrolBunk bunk = getBunk(bunkId);
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new BusinessException("An account with this email already exists.");
        }
        return createMember(bunk, new PetrolBunkMemberRequest(request.fullName().trim(), email,
                request.phone().trim(), request.password()));
    }

    private UserAccount createMember(PetrolBunk bunk, PetrolBunkMemberRequest request) {
        UserAccount member = new UserAccount(request.fullName(), request.email(), request.phone().trim(),
                passwordEncoder.encode(request.password()), Role.PETROL_BUNK_MEMBER,
                "Petrol bunk delivery member", null);
        member.setPetrolBunk(bunk);
        return userRepository.save(member);
    }

    @Transactional
    public FuelEmergencyView createEmergencyRequest(FuelEmergencyCreateRequest request) {
        double[] coordinates = locationService.resolveCoordinates(request.areaName(), request.latitude(), request.longitude());
        PetrolBunk nearest = bunkRepository.findByActiveTrue().stream()
                .min((a, b) -> Double.compare(distanceKm(coordinates[0], coordinates[1], a.getLatitude(), a.getLongitude()),
                        distanceKm(coordinates[0], coordinates[1], b.getLatitude(), b.getLongitude())))
                .orElseThrow(() -> new BusinessException("Emergency petrol delivery is not available yet. No petrol bunk partner is registered."));

        FuelEmergencyRequest emergency = new FuelEmergencyRequest();
        emergency.setRequestCode("VF-FUEL-" + Year.now().getValue() + "-" +
                UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase());
        emergency.setCustomerName(request.customerName().trim());
        emergency.setCustomerPhone(request.customerPhone().trim());
        emergency.setVehicleDetails(request.vehicleDetails() == null ? null : request.vehicleDetails().trim());
        emergency.setLitersRequested(request.litersRequested());
        emergency.setAreaName(request.areaName().trim());
        emergency.setAddressLine(request.addressLine().trim());
        emergency.setLatitude(coordinates[0]);
        emergency.setLongitude(coordinates[1]);
        emergency.setPetrolBunk(nearest);
        emergency.setStatus(FuelEmergencyStatus.REQUESTED);
        return FuelEmergencyView.from(requestRepository.save(emergency));
    }

    public FuelEmergencyView trackEmergency(String code, String phone) {
        FuelEmergencyRequest request = requestRepository.findByRequestCodeIgnoreCaseAndCustomerPhone(code.trim(), phone.trim())
                .orElseThrow(() -> new ResourceNotFoundException("No emergency request matched that code and phone number."));
        return FuelEmergencyView.from(request);
    }

    public List<FuelEmergencyView> getMemberRequests(UserAccount member) {
        requireActiveMember(member);
        return requestRepository.findAvailableForMember(member.getPetrolBunk().getId(), member.getId(), FuelEmergencyStatus.REQUESTED)
                .stream().map(FuelEmergencyView::from).toList();
    }

    @Transactional
    public FuelEmergencyView acceptRequest(Long requestId, UserAccount member) {
        requireActiveMember(member);
        FuelEmergencyRequest request = requestRepository.findByIdForUpdate(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Emergency request not found."));
        if (!request.getPetrolBunk().getId().equals(member.getPetrolBunk().getId())) {
            throw new BusinessException("You can only accept requests assigned to your petrol bunk.");
        }
        if (request.getStatus() != FuelEmergencyStatus.REQUESTED || request.getAssignedMember() != null) {
            throw new BusinessException("Another member has already accepted this request.");
        }
        request.setAssignedMember(member);
        request.setStatus(FuelEmergencyStatus.ACCEPTED);
        return FuelEmergencyView.from(requestRepository.save(request));
    }

    @Transactional
    public FuelEmergencyView updateRequest(Long requestId, FuelEmergencyStatusRequest update, UserAccount member) {
        requireActiveMember(member);
        FuelEmergencyRequest request = requestRepository.findByIdForUpdate(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Emergency request not found."));
        if (request.getAssignedMember() == null || !request.getAssignedMember().getId().equals(member.getId())) {
            throw new BusinessException("This request is not assigned to you.");
        }
        FuelEmergencyStatus next = update.status();
        boolean valid = (request.getStatus() == FuelEmergencyStatus.ACCEPTED && next == FuelEmergencyStatus.EN_ROUTE)
                || (request.getStatus() == FuelEmergencyStatus.EN_ROUTE && next == FuelEmergencyStatus.COMPLETED);
        if (!valid) throw new BusinessException("Update the request to the next available step.");
        request.setStatus(next);
        return FuelEmergencyView.from(requestRepository.save(request));
    }

    private void requireActiveMember(UserAccount member) {
        if (member.getRole() != Role.PETROL_BUNK_MEMBER || !member.isActive() || member.getPetrolBunk() == null
                || !member.getPetrolBunk().isActive()) {
            throw new BusinessException("An active petrol bunk member account is required.");
        }
    }

    private PetrolBunk getBunk(Long id) {
        return bunkRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Petrol bunk not found."));
    }

    private double distanceKm(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1), dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return 6371 * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }
}
