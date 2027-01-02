package com.voltfix.user.controller;

import com.voltfix.dto.*;
import com.voltfix.entity.*;
import com.voltfix.service.BookingService;
import com.voltfix.service.CatalogService;
import com.voltfix.service.HyderabadLocationService;
import com.voltfix.service.PricingService;
import com.voltfix.service.PetrolBunkService;
import com.voltfix.user.entity.CustomerAccount;
import com.voltfix.user.repository.CustomerAccountRepository;
import com.voltfix.user.service.CustomerAuthService;
import com.voltfix.user.service.CustomerJwtService;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class UserRestController {

    private final CatalogService catalogService;
    private final HyderabadLocationService locationService;
    private final PricingService pricingService;
    private final BookingService bookingService;
    private final PetrolBunkService petrolBunkService;
    private final CustomerAuthService customerAuthService;
    private final CustomerAccountRepository customerAccounts;
    private final CustomerJwtService customerJwtService;

    public UserRestController(CatalogService catalogService,
                              HyderabadLocationService locationService,
                              PricingService pricingService,
                              BookingService bookingService,
                              PetrolBunkService petrolBunkService,
                              CustomerAuthService customerAuthService,
                              CustomerAccountRepository customerAccounts,
                              CustomerJwtService customerJwtService) {
        this.catalogService = catalogService;
        this.locationService = locationService;
        this.pricingService = pricingService;
        this.bookingService = bookingService;
        this.petrolBunkService = petrolBunkService;
        this.customerAuthService = customerAuthService;
        this.customerAccounts = customerAccounts;
        this.customerJwtService = customerJwtService;
    }

    @PostMapping("/auth/register")
    public CustomerSession registerCustomer(@RequestBody RegisterCustomerRequest request) {
        CustomerAccount account = customerAuthService.register(request.contact(), request.fullName(), request.password());
        return CustomerSession.from(account, customerJwtService.issue(account.getId()));
    }

    @PostMapping("/auth/login")
    public CustomerSession loginCustomer(@RequestBody LoginCustomerRequest request) {
        CustomerAccount account = customerAuthService.login(request.contact(), request.password());
        return CustomerSession.from(account, customerJwtService.issue(account.getId()));
    }

    @GetMapping("/auth/session")
    public Map<String, Object> customerSession(HttpServletRequest request) {
        Long id = customerJwtService.customerId(request.getHeader("Authorization"));
        if (id == null) return Map.of("authenticated", false);
        CustomerAccount account = customerAccounts.findById(id).orElse(null);
        return account == null ? Map.of("authenticated", false) : Map.of("authenticated", true,
                "id", account.getId(), "name", account.getFullName(), "contact", account.getContact(), "contactType", account.getContactType());
    }

    @PostMapping("/auth/logout")
    public Map<String, Boolean> logoutCustomer() {
        return Map.of("loggedOut", true);
    }

    public record RegisterCustomerRequest(String contact, String fullName, String password) {}
    public record LoginCustomerRequest(String contact, String password) {}
    public record CustomerSession(boolean authenticated, Long id, String name, String contact, String contactType, String token) {
        static CustomerSession from(CustomerAccount account, String token) {
            return new CustomerSession(true, account.getId(), account.getFullName(), account.getContact(), account.getContactType(), token);
        }
    }

    @GetMapping("/localities")
    public List<HyderabadLocality> localities() {
        return locationService.getLocalities();
    }

    @GetMapping("/branches")
    public List<Branch> branches() {
        return catalogService.getActiveBranches();
    }

    @GetMapping("/branches/{id}/services")
    public List<HubServiceView> hubServices(@PathVariable Long id) {
        return catalogService.getHubServiceViews(id, true);
    }

    @GetMapping("/branches/nearest")
    public List<BranchDistanceDto> nearestBranches(@RequestParam(required = false) String area,
                                                   @RequestParam(required = false) Double lat,
                                                   @RequestParam(required = false) Double lng,
                                                   @RequestParam(required = false) VehicleType vehicleType) {
        double[] coords = locationService.resolveCoordinates(area, lat, lng);
        return locationService.rankBranchesByDistance(coords[0], coords[1], vehicleType);
    }

    @GetMapping("/services")
    public List<RepairService> services(@RequestParam(required = false) VehicleType vehicleType,
                                        @RequestParam(required = false) ServiceCategory category) {
        return catalogService.getActiveServices(vehicleType, category);
    }

    @PostMapping("/estimate")
    public EstimateResponse estimate(@Valid @RequestBody EstimateRequest request) {
        return pricingService.calculateEstimate(request);
    }

    @PostMapping("/bookings")
    public ResponseEntity<Map<String, Object>> createBooking(@Valid @RequestBody BookingRequest request, HttpServletRequest httpRequest) {
        if (customerJwtService.customerId(httpRequest.getHeader("Authorization")) == null)
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Log in to your customer account before booking."));
        Booking created = bookingService.createBooking(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "bookingCode", created.getBookingCode(),
                "status", created.getStatus(),
                "branchName", created.getBranch().getName(),
                "distanceKm", created.getDistanceKm(),
                "totalAmount", created.getTotalAmount()
        ));
    }

    @PostMapping("/emergency/petrol")
    public ResponseEntity<FuelEmergencyView> createFuelEmergency(@Valid @RequestBody FuelEmergencyCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(petrolBunkService.createEmergencyRequest(request));
    }

    @GetMapping("/emergency/petrol/track")
    public FuelEmergencyView trackFuelEmergency(@RequestParam String code, @RequestParam String phone) {
        return petrolBunkService.trackEmergency(code, phone);
    }

    @GetMapping("/bookings/track")
    public Map<String, Object> track(@RequestParam String code, @RequestParam String phone) {
        Booking b = bookingService.trackBooking(code, phone);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("bookingCode", b.getBookingCode());
        response.put("status", b.getStatus());
        response.put("statusLabel", b.getStatus().getDisplayName());
        response.put("branchName", b.getBranch().getName());
        response.put("branchLatitude", b.getBranch().getLatitude());
        response.put("branchLongitude", b.getBranch().getLongitude());
        response.put("branchPhone", b.getBranch().getPhone());
        response.put("mechanicName", b.getAssignedMechanic() != null ? b.getAssignedMechanic().getFullName() : "Unassigned");
        response.put("mechanicPhone", b.getAssignedMechanic() != null ? b.getAssignedMechanic().getPhone() : "");
        response.put("totalAmount", b.getTotalAmount());
        response.put("paymentStatus", b.getPaymentStatus());
        response.put("preferredDate", b.getPreferredDate().toString());
        response.put("preferredSlot", b.getPreferredSlot());
        response.put("serviceMode", b.getServiceMode());
        boolean trackingAllowed = b.getStatus() != BookingStatus.PENDING
                && b.getStatus() != BookingStatus.COMPLETED
                && b.getStatus() != BookingStatus.CANCELLED;
        java.time.LocalDateTime freshnessCutoff = java.time.LocalDateTime.now().minusSeconds(90);
        boolean customerLocationIsFresh = trackingAllowed
                && b.getCustomerTrackingLatitude() != null
                && b.getCustomerTrackingLongitude() != null
                && b.getCustomerTrackingUpdatedAt() != null
                && b.getCustomerTrackingUpdatedAt().isAfter(freshnessCutoff);
        UserAccount assignedMechanic = b.getAssignedMechanic();
        boolean mechanicLocationIsFresh = trackingAllowed
                && assignedMechanic != null
                && assignedMechanic.getMechanicLocationLatitude() != null
                && assignedMechanic.getMechanicLocationLongitude() != null
                && assignedMechanic.getMechanicLocationUpdatedAt() != null
                && assignedMechanic.getMechanicLocationUpdatedAt().isAfter(freshnessCutoff);
        response.put("trackingAllowed", trackingAllowed);
        response.put("customerSharingLive", customerLocationIsFresh);
        response.put("mechanicSharingLive", mechanicLocationIsFresh);
        response.put("customerLatitude", customerLocationIsFresh ? b.getCustomerTrackingLatitude() : null);
        response.put("customerLongitude", customerLocationIsFresh ? b.getCustomerTrackingLongitude() : null);
        response.put("locationUpdatedAt", customerLocationIsFresh ? b.getCustomerTrackingUpdatedAt() : null);
        response.put("mechanicLatitude", mechanicLocationIsFresh
                ? assignedMechanic.getMechanicLocationLatitude() : null);
        response.put("mechanicLongitude", mechanicLocationIsFresh
                ? assignedMechanic.getMechanicLocationLongitude() : null);
        response.put("mechanicLocationUpdatedAt", mechanicLocationIsFresh
                ? assignedMechanic.getMechanicLocationUpdatedAt() : null);
        if (customerLocationIsFresh && mechanicLocationIsFresh) {
            double distKm = bookingService.distanceKm(
                    b.getCustomerTrackingLatitude(), b.getCustomerTrackingLongitude(),
                    assignedMechanic.getMechanicLocationLatitude(), assignedMechanic.getMechanicLocationLongitude());
            response.put("mechanicDistanceKm", Math.round(distKm * 100.0) / 100.0);
        } else {
            response.put("mechanicDistanceKm", null);
        }
        return response;
    }

    @PostMapping("/bookings/track/location")
    public Map<String, Object> updateCustomerLocation(@RequestParam String code,
                                                       @RequestParam String phone,
                                                       @RequestBody CustomerLocationRequest request) {
        Booking b = bookingService.updateCustomerTrackingLocation(code, phone, request.latitude(), request.longitude());
        return Map.of("status", b.getStatus(), "statusLabel", b.getStatus().getDisplayName(),
                "latitude", b.getCustomerTrackingLatitude(), "longitude", b.getCustomerTrackingLongitude(),
                "updatedAt", b.getCustomerTrackingUpdatedAt());
    }

    @DeleteMapping("/bookings/track/location")
    public Map<String, Boolean> stopCustomerLocation(@RequestParam String code, @RequestParam String phone) {
        bookingService.clearCustomerTrackingLocation(code, phone);
        return Map.of("sharing", false);
    }

    public record CustomerLocationRequest(double latitude, double longitude) {}
}
