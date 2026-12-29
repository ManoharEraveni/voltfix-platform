package com.voltfix.service;

import com.voltfix.dto.HubCreateRequest;
import com.voltfix.dto.HubServiceView;
import com.voltfix.dto.HubServiceCreateRequest;
import com.voltfix.dto.MechanicCreateRequest;
import com.voltfix.entity.*;
import com.voltfix.exception.BusinessException;
import com.voltfix.exception.ResourceNotFoundException;
import com.voltfix.repository.BranchRepository;
import com.voltfix.repository.HubServiceOfferingRepository;
import com.voltfix.repository.RepairServiceRepository;
import com.voltfix.repository.UserAccountRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class CatalogService {

    private final BranchRepository branchRepository;
    private final RepairServiceRepository serviceRepository;
    private final HubServiceOfferingRepository offeringRepository;
    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;

    public CatalogService(BranchRepository branchRepository,
                          RepairServiceRepository serviceRepository,
                          HubServiceOfferingRepository offeringRepository,
                          UserAccountRepository userAccountRepository,
                          PasswordEncoder passwordEncoder) {
        this.branchRepository = branchRepository;
        this.serviceRepository = serviceRepository;
        this.offeringRepository = offeringRepository;
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // --- Hubs / Branches ---
    public List<Branch> getActiveBranches() {
        return branchRepository.findByActiveTrueOrderByNameAsc();
    }

    public List<Branch> getAllBranches() {
        return branchRepository.findAll();
    }

    public Branch getBranchById(Long id) {
        return branchRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hub not found with id: " + id));
    }

    @Transactional
    public Branch createHubWithLogin(HubCreateRequest req) {
        String code = req.getCode().trim().toUpperCase();
        if (branchRepository.existsByCode(code)) {
            throw new BusinessException("Hub code already exists: " + code);
        }
        String email = req.getManagerEmail().trim().toLowerCase();
        if (userAccountRepository.existsByEmailIgnoreCase(email)) {
            throw new BusinessException("Hub login email already exists: " + email);
        }

        Branch branch = new Branch(
                code,
                req.getName().trim(),
                req.getArea().trim(),
                req.getAddress().trim(),
                req.getPincode().trim(),
                req.getPhone().trim(),
                req.getWhatsappNumber().trim(),
                req.getLatitude(),
                req.getLongitude(),
                req.getOpenHours().trim(),
                true
        );
        branch.setServiceCatalogInitialized(true);
        Branch savedBranch = branchRepository.save(branch);
        savedBranch.setSupportedVehicleTypes(req.getSupportedVehicleTypes());
        branchRepository.save(savedBranch);

        // Create dedicated login account for THIS hub
        UserAccount hubLogin = new UserAccount(
                req.getManagerName().trim(),
                email,
                req.getPhone().trim(),
                passwordEncoder.encode(req.getManagerPassword()),
                Role.HUB_MANAGER,
                "Hub Manager - " + savedBranch.getArea(),
                savedBranch
        );
        userAccountRepository.save(hubLogin);

        return savedBranch;
    }

    @Transactional
    public Branch updateBranch(Long id, Branch form) {
        Branch existing = getBranchById(id);
        existing.setName(form.getName().trim());
        existing.setArea(form.getArea().trim());
        existing.setAddress(form.getAddress().trim());
        existing.setPincode(form.getPincode().trim());
        existing.setPhone(form.getPhone().trim());
        existing.setWhatsappNumber(form.getWhatsappNumber().trim());
        existing.setLatitude(form.getLatitude());
        existing.setLongitude(form.getLongitude());
        existing.setOpenHours(form.getOpenHours().trim());
        existing.setSupportedVehicleTypes(form.getSupportedVehicleTypes());
        return branchRepository.save(existing);
    }

    @Transactional
    public void toggleBranchStatus(Long id) {
        Branch branch = getBranchById(id);
        branch.setActive(!branch.isActive());
        branchRepository.save(branch);
    }

    public List<UserAccount> getAllHubManagers() {
        return userAccountRepository.findByRoleOrderByFullNameAsc(Role.HUB_MANAGER);
    }

    public Optional<UserAccount> getHubManagerForBranch(Long branchId) {
        return userAccountRepository.findFirstByRoleAndBranchId(Role.HUB_MANAGER, branchId);
    }

    @Transactional
    public void resetUserPassword(Long userId, String newPassword) {
        if (newPassword == null || newPassword.trim().length() < 6) {
            throw new BusinessException("New password must be at least 6 characters.");
        }
        UserAccount user = userAccountRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User account not found."));
        user.setPasswordHash(passwordEncoder.encode(newPassword.trim()));
        userAccountRepository.save(user);
    }

    // --- Global Repair Services ---
    public List<RepairService> getActiveServices(VehicleType vehicleType, ServiceCategory category) {
        if (vehicleType != null && category != null) {
            return serviceRepository.findByActiveTrueAndVehicleTypeAndCategoryOrderByBasePriceAsc(vehicleType, category);
        }
        if (vehicleType != null) {
            return serviceRepository.findByActiveTrueAndVehicleTypeOrderByCategoryAscBasePriceAsc(vehicleType);
        }
        return serviceRepository.findByActiveTrueOrderByVehicleTypeAscCategoryAscBasePriceAsc();
    }

    public List<RepairService> getAllServices() {
        return serviceRepository.findAll();
    }

    public RepairService getServiceById(Long id) {
        return serviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service not found with id: " + id));
    }

    @Transactional
    public RepairService saveService(RepairService service) {
        if (service.getId() == null && serviceRepository.existsByCode(service.getCode().trim().toUpperCase())) {
            throw new BusinessException("Service code already exists: " + service.getCode());
        }
        service.setCode(service.getCode().trim().toUpperCase());
        return serviceRepository.save(service);
    }

    @Transactional
    public RepairService updateService(Long id, RepairService form) {
        RepairService existing = getServiceById(id);
        existing.setName(form.getName().trim());
        existing.setDescription(form.getDescription().trim());
        existing.setCategory(form.getCategory());
        existing.setVehicleType(form.getVehicleType());
        existing.setBasePrice(form.getBasePrice().setScale(2, RoundingMode.HALF_UP));
        existing.setEstimatedMinutes(form.getEstimatedMinutes());
        existing.setWarrantyDays(form.getWarrantyDays());
        existing.setDoorstepEligible(form.isDoorstepEligible());
        return serviceRepository.save(existing);
    }

    @Transactional
    public void toggleServiceStatus(Long id) {
        RepairService service = getServiceById(id);
        service.setActive(!service.isActive());
        serviceRepository.save(service);
    }

    // --- Per-Hub Service Offerings & Custom Rates ---
    public List<HubServiceView> getHubServiceViews(Long branchId, boolean onlyAvailable) {
        if (onlyAvailable && !getBranchById(branchId).isActive()) {
            throw new ResourceNotFoundException("This hub is currently unavailable.");
        }
        Map<Long, HubServiceOffering> offerings = offeringRepository.findByBranchId(branchId)
                .stream()
                .collect(Collectors.toMap(o -> o.getService().getId(), o -> o, (a, b) -> a));

        return serviceRepository.findByActiveTrueOrderByVehicleTypeAscCategoryAscBasePriceAsc().stream()
                .map(svc -> {
                    HubServiceOffering off = offerings.get(svc.getId());
                    boolean avail = off != null && off.isAvailable();
                    BigDecimal custom = (off != null) ? off.getCustomPrice() : null;
                    BigDecimal effective = (custom != null) ? custom : svc.getBasePrice();
                    return new HubServiceView(svc, effective, custom, avail, custom != null);
                })
                .filter(v -> !onlyAvailable || v.availableAtHub())
                .toList();
    }

    @Transactional
    public HubServiceOffering saveHubServiceOffering(Long branchId, Long serviceId, BigDecimal customPrice, boolean available) {
        Branch branch = getBranchById(branchId);
        RepairService service = getServiceById(serviceId);

        HubServiceOffering offering = offeringRepository.findByBranchIdAndServiceId(branchId, serviceId)
                .orElseGet(() -> new HubServiceOffering(branch, service, null, true));

        if (customPrice != null && customPrice.compareTo(BigDecimal.ZERO) > 0) {
            offering.setCustomPrice(customPrice.setScale(2, RoundingMode.HALF_UP));
        } else {
            offering.setCustomPrice(null); // reset to global base price
        }
        offering.setAvailable(available);
        return offeringRepository.save(offering);
    }

    @Transactional
    public void removeHubServiceOffering(Long branchId, Long serviceId) {
        offeringRepository.findByBranchIdAndServiceId(branchId, serviceId)
                .ifPresent(offeringRepository::delete);
    }

    @Transactional
    public RepairService createHubService(Long branchId, HubServiceCreateRequest request) {
        Branch branch = getBranchById(branchId);
        String code = ("HUB-" + branchId + "-" + UUID.randomUUID().toString().substring(0, 8)).toUpperCase();
        RepairService service = new RepairService(code, request.name().trim(), request.description().trim(),
                request.category(), request.vehicleType(), request.basePrice().setScale(2, RoundingMode.HALF_UP),
                request.estimatedMinutes(), request.warrantyDays(), request.doorstepEligible());
        RepairService saved = serviceRepository.save(service);
        offeringRepository.save(new HubServiceOffering(branch, saved, null, true));
        return saved;
    }

    // --- Mechanics ---
    public List<UserAccount> getAllMechanics() {
        return userAccountRepository.findByRoleOrderByFullNameAsc(Role.MECHANIC);
    }

    public List<UserAccount> getMechanicsForBranch(Long branchId) {
        return userAccountRepository.findByRoleAndBranchIdOrderByFullNameAsc(Role.MECHANIC, branchId);
    }

    public List<UserAccount> getActiveMechanicsForBranch(Long branchId) {
        return userAccountRepository.findByRoleAndActiveTrueAndBranchIdOrderByFullNameAsc(Role.MECHANIC, branchId);
    }

    @Transactional
    public UserAccount createMechanic(MechanicCreateRequest request) {
        if (userAccountRepository.existsByEmailIgnoreCase(request.getEmail().trim())) {
            throw new BusinessException("An account with email already exists: " + request.getEmail());
        }
        Branch branch = getBranchById(request.getBranchId());
        if (!branch.isActive()) {
            throw new BusinessException("Assign mechanics only to an active hub.");
        }
        UserAccount mechanic = new UserAccount(
                request.getFullName().trim(),
                request.getEmail().trim().toLowerCase(),
                request.getPhone().trim(),
                passwordEncoder.encode(request.getPassword()),
                Role.MECHANIC,
                request.getSpecialization().trim(),
                branch
        );
        return userAccountRepository.save(mechanic);
    }

    @Transactional
    public void toggleMechanicActive(Long id, Long requiredBranchId) {
        UserAccount mechanic = userAccountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mechanic not found."));
        if (mechanic.getRole() != Role.MECHANIC || mechanic.getBranch() == null
                || !mechanic.getBranch().getId().equals(requiredBranchId)) {
            throw new BusinessException("You can only manage mechanics assigned to your hub.");
        }
        mechanic.setActive(!mechanic.isActive());
        userAccountRepository.save(mechanic);
    }

    @Transactional
    public void toggleUserActive(Long id) {
        UserAccount user = userAccountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found."));
        user.setActive(!user.isActive());
        userAccountRepository.save(user);
    }
}
