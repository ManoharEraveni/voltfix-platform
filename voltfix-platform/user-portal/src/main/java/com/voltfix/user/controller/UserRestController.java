package com.voltfix.user.controller;

import com.voltfix.dto.*;
import com.voltfix.entity.*;
import com.voltfix.service.BookingService;
import com.voltfix.service.CatalogService;
import com.voltfix.service.HyderabadLocationService;
import com.voltfix.service.PricingService;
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

    public UserRestController(CatalogService catalogService,
                              HyderabadLocationService locationService,
                              PricingService pricingService,
                              BookingService bookingService) {
        this.catalogService = catalogService;
        this.locationService = locationService;
        this.pricingService = pricingService;
        this.bookingService = bookingService;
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
                                                   @RequestParam(required = false) Double lng) {
        double[] coords = locationService.resolveCoordinates(area, lat, lng);
        return locationService.rankBranchesByDistance(coords[0], coords[1]);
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

    @GetMapping("/bookings/track")
    public Map<String, Object> track(@RequestParam String code, @RequestParam String phone) {
        Booking b = bookingService.trackBooking(code, phone);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("bookingCode", b.getBookingCode());
        response.put("status", b.getStatus());
        response.put("statusLabel", b.getStatus().getDisplayName());
        response.put("branchName", b.getBranch().getName());
        response.put("branchPhone", b.getBranch().getPhone());
        response.put("mechanicName", b.getAssignedMechanic() != null ? b.getAssignedMechanic().getFullName() : "Unassigned");
        response.put("mechanicPhone", b.getAssignedMechanic() != null ? b.getAssignedMechanic().getPhone() : "");
        response.put("totalAmount", b.getTotalAmount());
        response.put("paymentStatus", b.getPaymentStatus());
        response.put("preferredDate", b.getPreferredDate().toString());
        response.put("preferredSlot", b.getPreferredSlot());
        return response;
    }
}
