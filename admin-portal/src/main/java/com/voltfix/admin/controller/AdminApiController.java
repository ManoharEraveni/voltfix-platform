package com.voltfix.admin.controller;

import com.voltfix.dto.*;
import com.voltfix.entity.*;
import com.voltfix.exception.BusinessException;
import com.voltfix.exception.ResourceNotFoundException;
import com.voltfix.repository.UserAccountRepository;
import com.voltfix.service.BookingService;
import com.voltfix.service.CatalogService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class AdminApiController {
    private final BookingService bookingService;
    private final CatalogService catalogService;
    private final UserAccountRepository users;

    public AdminApiController(BookingService bookingService, CatalogService catalogService, UserAccountRepository users) {
        this.bookingService = bookingService;
        this.catalogService = catalogService;
        this.users = users;
    }

    @GetMapping("/csrf")
    public Map<String, String> csrf(CsrfToken token) {
        return Map.of("token", token.getToken(), "headerName", token.getHeaderName(), "parameterName", token.getParameterName());
    }

    @GetMapping("/session")
    public Map<String, Object> session(Authentication auth) {
        if (auth == null || !auth.isAuthenticated() || auth.getPrincipal().equals("anonymousUser")) return Map.of("authenticated", false);
        UserAccount u = users.findByEmailIgnoreCase(auth.getName()).orElse(null);
        if (u == null) return Map.of("authenticated", false);
        return Map.of("authenticated", true, "id", u.getId(), "name", u.getFullName(), "email", u.getEmail(),
                "role", u.getRole().name(), "branchId", u.getBranch() == null ? 0 : u.getBranch().getId());
    }

    @GetMapping("/admin/dashboard")
    public DashboardView adminDashboard(@RequestParam(required = false) BookingStatus status,
                                        @RequestParam(required = false) Long branchId) {
        return new DashboardView(bookingService.getDashboardStats(), views(bookingService.getAllBookings(status, branchId)),
                catalogService.getAllBranches(), List.of());
    }

    @PostMapping("/admin/bookings/{id}/assign")
    public BookingView adminAssign(@PathVariable Long id, @RequestBody AssignmentRequest request) {
        if (request.mechanicId() != null) {
            throw new BusinessException("Mechanic assignments are managed by hub managers.");
        }
        return BookingView.from(bookingService.assignMechanic(id, request.mechanicId(), request.status(), request.paymentStatus(), null));
    }

    @GetMapping("/admin/hubs")
    public List<HubView> hubs() {
        return catalogService.getAllBranches().stream().map(b -> new HubView(b,
                catalogService.getHubManagerForBranch(b.getId()).map(StaffView::from).orElse(null))).toList();
    }

    @PostMapping("/admin/hubs")
    @ResponseStatus(HttpStatus.CREATED)
    public HubView createHub(@Valid @RequestBody HubCreateRequest request) {
        Branch branch = catalogService.createHubWithLogin(request);
        return new HubView(branch, catalogService.getHubManagerForBranch(branch.getId()).map(StaffView::from).orElse(null));
    }

    @PutMapping("/admin/hubs/{id}")
    public Branch updateHub(@PathVariable Long id, @RequestBody Branch request) { return catalogService.updateBranch(id, request); }

    @PatchMapping("/admin/hubs/{id}/toggle")
    public Branch toggleHub(@PathVariable Long id) { catalogService.toggleBranchStatus(id); return catalogService.getBranchById(id); }

    @PostMapping("/admin/hubs/logins/{userId}/password")
    public Map<String, Boolean> resetHubPassword(@PathVariable Long userId, @RequestBody PasswordRequest request) {
        catalogService.resetUserPassword(userId, request.newPassword()); return Map.of("updated", true);
    }

    @GetMapping("/admin/hubs/{id}/services")
    public List<HubServiceView> hubServices(@PathVariable Long id) { return catalogService.getHubServiceViews(id, false); }

    @PutMapping("/admin/hubs/{id}/services")
    public Map<String, Boolean> saveHubService(@PathVariable Long id, @RequestBody OfferingRequest request) {
        catalogService.saveHubServiceOffering(id, request.serviceId(), request.customPrice(), request.available());
        return Map.of("saved", true);
    }

    @GetMapping("/admin/services")
    public List<RepairService> services() { return catalogService.getAllServices(); }

    @PostMapping("/admin/services")
    @ResponseStatus(HttpStatus.CREATED)
    public RepairService createService(@Valid @RequestBody RepairService request) { return catalogService.saveService(request); }

    @PutMapping("/admin/services/{id}")
    public RepairService updateService(@PathVariable Long id, @RequestBody RepairService request) { request.setId(id); return catalogService.updateService(id, request); }

    @PatchMapping("/admin/services/{id}/toggle")
    public Map<String, Boolean> toggleService(@PathVariable Long id) { catalogService.toggleServiceStatus(id); return Map.of("updated", true); }

    @GetMapping("/hub/dashboard")
    public DashboardView hubDashboard(Authentication auth, @RequestParam(required = false) BookingStatus status) {
        UserAccount user = currentUser(auth); Long branchId = requiredBranch(user).getId();
        return new DashboardView(bookingService.getHubDashboardStats(branchId), views(bookingService.getAllBookings(status, branchId)),
                List.of(user.getBranch()), staff(bookingService.getAvailableMechanicsForBranch(branchId)));
    }

    @PostMapping("/hub/bookings/{id}/assign")
    public BookingView hubAssign(Authentication auth, @PathVariable Long id, @RequestBody AssignmentRequest request) {
        Long branchId = requiredBranch(currentUser(auth)).getId();
        return BookingView.from(bookingService.assignMechanic(id, request.mechanicId(), request.status(), request.paymentStatus(), branchId));
    }

    @GetMapping("/hub/services")
    public List<HubServiceView> managerHubServices(Authentication auth) {
        return catalogService.getHubServiceViews(requiredBranch(currentUser(auth)).getId(), false);
    }

    @PutMapping("/hub/services/{serviceId}")
    public Map<String, Boolean> updateHubService(Authentication auth, @PathVariable Long serviceId, @RequestBody OfferingRequest request) {
        catalogService.saveHubServiceOffering(requiredBranch(currentUser(auth)).getId(), serviceId, request.customPrice(), request.available());
        return Map.of("saved", true);
    }

    @PostMapping("/hub/services")
    @ResponseStatus(HttpStatus.CREATED)
    public RepairService createHubService(Authentication auth, @Valid @RequestBody HubServiceCreateRequest request) {
        return catalogService.createHubService(requiredBranch(currentUser(auth)).getId(), request);
    }

    @DeleteMapping("/hub/services/{serviceId}")
    public Map<String, Boolean> removeHubService(Authentication auth, @PathVariable Long serviceId) {
        catalogService.removeHubServiceOffering(requiredBranch(currentUser(auth)).getId(), serviceId);
        return Map.of("removed", true);
    }

    @GetMapping("/hub/mechanics")
    public List<StaffView> hubMechanics(Authentication auth) { return staff(catalogService.getMechanicsForBranch(requiredHubManager(auth).getBranch().getId())); }

    @PostMapping("/hub/mechanics")
    @ResponseStatus(HttpStatus.CREATED)
    public StaffView createHubMechanic(Authentication auth, @Valid @RequestBody MechanicCreateRequest request) {
        request.setBranchId(requiredHubManager(auth).getBranch().getId());
        return StaffView.from(catalogService.createMechanic(request));
    }

    @PatchMapping("/hub/mechanics/{id}/toggle")
    public Map<String, Boolean> toggleHubMechanic(Authentication auth, @PathVariable Long id) {
        Long branchId = requiredHubManager(auth).getBranch().getId();
        catalogService.toggleMechanicActive(id, branchId);
        return Map.of("updated", true);
    }

    @GetMapping("/mechanic/jobs")
    public List<BookingView> mechanicJobs(Authentication auth) {
        UserAccount mechanic = currentUser(auth);
        return bookingService.getBookingsForMechanic(mechanic).stream()
                .map(booking -> BookingView.forMechanic(booking, mechanic.getId()))
                .toList();
    }

    @PutMapping("/mechanic/location")
    public Map<String, Object> updateMechanicLocation(Authentication auth, @RequestBody LocationRequest request) {
        UserAccount mechanic = bookingService.updateMechanicLocation(
                currentUser(auth), request.latitude(), request.longitude());
        return Map.of("latitude", mechanic.getMechanicLocationLatitude(),
                "longitude", mechanic.getMechanicLocationLongitude(),
                "updatedAt", mechanic.getMechanicLocationUpdatedAt());
    }

    @DeleteMapping("/mechanic/location")
    public Map<String, Boolean> stopMechanicLocation(Authentication auth) {
        bookingService.clearMechanicLocation(currentUser(auth));
        return Map.of("sharing", false);
    }

    @PutMapping("/mechanic/jobs/{id}")
    public BookingView updateMechanicJob(Authentication auth, @PathVariable Long id, @RequestBody MechanicJobUpdateRequest request) {
        return BookingView.from(bookingService.updateByMechanic(id, currentUser(auth), request));
    }

    private UserAccount currentUser(Authentication auth) {
        return users.findByEmailIgnoreCase(auth.getName()).orElseThrow(() -> new ResourceNotFoundException("Account not found."));
    }
    private Branch requiredBranch(UserAccount user) {
        if (user.getBranch() == null) throw new BusinessException("No hub is assigned to this account.");
        return user.getBranch();
    }
    private UserAccount requiredHubManager(Authentication auth) {
        UserAccount user = currentUser(auth);
        if (user.getRole() != Role.HUB_MANAGER) throw new BusinessException("Only hub managers can manage mechanics.");
        requiredBranch(user);
        return user;
    }
    private List<StaffView> staff(List<UserAccount> list) { return list.stream().map(StaffView::from).toList(); }
    private List<BookingView> views(List<Booking> list) { return list.stream().map(BookingView::from).toList(); }

    public record DashboardView(DashboardStatsDto stats, List<BookingView> bookings, List<Branch> branches, List<StaffView> mechanics) {}
    public record HubView(Branch branch, StaffView manager) {}
    public record AssignmentRequest(Long mechanicId, BookingStatus status, PaymentStatus paymentStatus) {}
    public record LocationRequest(double latitude, double longitude) {}
    public record OfferingRequest(Long serviceId, BigDecimal customPrice, boolean available) {}
    public record PasswordRequest(String newPassword) {}
    public record StaffView(Long id, String fullName, String email, String phone, Role role, String specialization,
                            Long branchId, String branchName, boolean active) {
        static StaffView from(UserAccount u) { return new StaffView(u.getId(), u.getFullName(), u.getEmail(), u.getPhone(), u.getRole(),
                u.getSpecialization(), u.getBranch() == null ? null : u.getBranch().getId(), u.getBranch() == null ? null : u.getBranch().getName(), u.isActive()); }
    }
    public record BookingView(Long id, String bookingCode, String customerName, String customerPhone, String customerEmail,
                              VehicleType vehicleType, String vehicleBrandModel, String registrationNumber, ServiceMode serviceMode,
                              UrgencyLevel urgencyLevel, String areaName, String addressLine, String issueNotes,
                              BigDecimal distanceKm, LocalDate preferredDate, String preferredSlot, BigDecimal serviceSubtotal,
                              BigDecimal totalAmount, BigDecimal extraPartsCharge, BookingStatus status, PaymentStatus paymentStatus,
                              Long branchId, String branchName, Long assignedMechanicId, String assignedMechanicName,
                              String mechanicNotes, LocalDateTime createdAt, Double customerLatitude, Double customerLongitude,
                              LocalDateTime locationUpdatedAt, Double serviceLatitude, Double serviceLongitude,
                              Double branchLatitude, Double branchLongitude) {
        static BookingView from(Booking b) { return create(b, false); }
        static BookingView forMechanic(Booking b, Long mechanicId) {
            boolean assignedToThisMechanic = b.getAssignedMechanic() != null
                    && b.getAssignedMechanic().getId().equals(mechanicId);
            boolean customerLocationIsFresh = b.getCustomerTrackingLatitude() != null
                    && b.getCustomerTrackingLongitude() != null
                    && b.getCustomerTrackingUpdatedAt() != null
                    && b.getCustomerTrackingUpdatedAt().isAfter(LocalDateTime.now().minusSeconds(90))
                    && b.getStatus() != BookingStatus.PENDING
                    && b.getStatus() != BookingStatus.COMPLETED
                    && b.getStatus() != BookingStatus.CANCELLED;
            return create(b, assignedToThisMechanic, assignedToThisMechanic && customerLocationIsFresh);
        }
        private static BookingView create(Booking b, boolean includeCustomerLocation) { return create(b, includeCustomerLocation, includeCustomerLocation); }
        private static BookingView create(Booking b, boolean includeCustomerLocation, boolean includeCustomerLiveLocation) { return new BookingView(b.getId(), b.getBookingCode(), b.getCustomerName(), b.getCustomerPhone(), b.getCustomerEmail(),
                b.getVehicleType(), b.getVehicleBrandModel(), b.getRegistrationNumber(), b.getServiceMode(), b.getUrgencyLevel(), b.getAreaName(), b.getAddressLine(),
                b.getIssueNotes(), b.getDistanceKm(), b.getPreferredDate(), b.getPreferredSlot(), b.getServiceSubtotal(), b.getTotalAmount(), b.getExtraPartsCharge(),
                b.getStatus(), b.getPaymentStatus(), b.getBranch().getId(), b.getBranch().getName(),
                b.getAssignedMechanic() == null ? null : b.getAssignedMechanic().getId(),
                b.getAssignedMechanic() == null ? null : b.getAssignedMechanic().getFullName(), b.getMechanicNotes(), b.getCreatedAt(),
                includeCustomerLiveLocation ? b.getCustomerTrackingLatitude() : null,
                includeCustomerLiveLocation ? b.getCustomerTrackingLongitude() : null,
                includeCustomerLiveLocation ? b.getCustomerTrackingUpdatedAt() : null,
                includeCustomerLocation ? b.getLatitude() : null,
                includeCustomerLocation ? b.getLongitude() : null,
                b.getBranch().getLatitude(), b.getBranch().getLongitude()); }
    }
}
