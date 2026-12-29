package com.voltfix.user.controller;

import com.voltfix.dto.*;
import com.voltfix.entity.*;
import com.voltfix.service.BookingService;
import com.voltfix.service.CatalogService;
import com.voltfix.service.HyderabadLocationService;
import com.voltfix.service.PricingService;
import com.voltfix.service.PetrolBunkService;
import jakarta.validation.Valid;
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

    public UserRestController(CatalogService catalogService,
                              HyderabadLocationService locationService,
                              PricingService pricingService,
                              BookingService bookingService,
                              PetrolBunkService petrolBunkService) {
        this.catalogService = catalogService;
        this.locationService = locationService;
        this.pricingService = pricingService;
        this.bookingService = bookingService;
        this.petrolBunkService = petrolBunkService;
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
    public ResponseEntity<Map<String, Object>> createBooking(@Valid @RequestBody BookingRequest request) {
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
        response.put("customerLatitude", b.getCustomerTrackingLatitude());
        response.put("customerLongitude", b.getCustomerTrackingLongitude());
        response.put("locationUpdatedAt", b.getCustomerTrackingUpdatedAt());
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

    public record CustomerLocationRequest(double latitude, double longitude) {}
}
