package com.voltfix.user.controller;

import com.voltfix.dto.BookingRequest;
import com.voltfix.dto.BranchDistanceDto;
import com.voltfix.entity.*;
import com.voltfix.exception.BusinessException;
import com.voltfix.exception.ResourceNotFoundException;
import com.voltfix.service.BookingService;
import com.voltfix.service.CatalogService;
import com.voltfix.service.HyderabadLocationService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
public class UserWebController {

    private static final List<String> TIME_SLOTS = List.of(
            "08:00 AM - 10:00 AM",
            "10:00 AM - 12:00 PM",
            "12:00 PM - 02:00 PM",
            "02:00 PM - 04:00 PM",
            "04:00 PM - 06:00 PM",
            "06:00 PM - 08:00 PM"
    );

    private final CatalogService catalogService;
    private final HyderabadLocationService locationService;
    private final BookingService bookingService;

    public UserWebController(CatalogService catalogService,
                             HyderabadLocationService locationService,
                             BookingService bookingService) {
        this.catalogService = catalogService;
        this.locationService = locationService;
        this.bookingService = bookingService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("branches", catalogService.getActiveBranches());
        model.addAttribute("featuredServices", catalogService.getActiveServices(VehicleType.EV_SCOOTER, null));
        model.addAttribute("allServicesCount", catalogService.getActiveServices(null, null).size());
        model.addAttribute("localities", locationService.getLocalities());
        model.addAttribute("vehicleTypes", VehicleType.values());
        return "index";
    }

    @GetMapping("/services")
    public String services(@RequestParam(required = false) VehicleType vehicleType,
                           @RequestParam(required = false) ServiceCategory category,
                           Model model) {
        model.addAttribute("services", catalogService.getActiveServices(vehicleType, category));
        model.addAttribute("selectedVehicleType", vehicleType);
        model.addAttribute("selectedCategory", category);
        model.addAttribute("vehicleTypes", VehicleType.values());
        model.addAttribute("categories", ServiceCategory.values());
        return "services";
    }

    @GetMapping("/branches")
    public String branches(@RequestParam(required = false) String area,
                           @RequestParam(required = false) Double lat,
                           @RequestParam(required = false) Double lng,
                           Model model) {
        double[] coords = locationService.resolveCoordinates(area, lat, lng);
        List<BranchDistanceDto> ranked = locationService.rankBranchesByDistance(coords[0], coords[1]);
        model.addAttribute("rankedBranches", ranked);
        model.addAttribute("localities", locationService.getLocalities());
        model.addAttribute("selectedArea", area != null ? area : "Ameerpet");
        model.addAttribute("hasCustomLocation", area != null || (lat != null && lng != null));
        return "branches";
    }

    /** Shows a specific Hyderabad hub's LIVE offered services & custom repair rates (set from Admin/Hub portal). */
    @GetMapping("/branches/{id}")
    public String hubDetail(@PathVariable Long id, Model model) {
        Branch hub = catalogService.getBranchById(id);
        model.addAttribute("hub", hub);
        model.addAttribute("offerings", catalogService.getHubServiceViews(id, true));
        model.addAttribute("mechanicsCount", catalogService.getActiveMechanicsForBranch(id).size());
        return "hub-detail";
    }

    @GetMapping("/book")
    public String showBookingForm(@RequestParam(required = false) Long branchId,
                                  @RequestParam(required = false) Long serviceId,
                                  @RequestParam(required = false) VehicleType vehicleType,
                                  @RequestParam(required = false) String area,
                                  Model model) {
        BookingRequest req = new BookingRequest();
        req.setBranchId(branchId);
        req.setPreferredDate(LocalDate.now());
        if (vehicleType != null) req.setVehicleType(vehicleType);
        req.setAreaName((area != null && !area.isBlank()) ? area : "Madhapur");
        if (serviceId != null) {
            req.setServiceIds(List.of(serviceId));
            try {
                req.setVehicleType(catalogService.getServiceById(serviceId).getVehicleType());
            } catch (ResourceNotFoundException ignored) {
            }
        }
        populateBookingModel(model, req);
        return "book";
    }

    @PostMapping("/book")
    public String submitBooking(@Valid @ModelAttribute("bookingRequest") BookingRequest req,
                                BindingResult result,
                                Model model,
                                RedirectAttributes ra) {
        if (result.hasErrors()) {
            populateBookingModel(model, req);
            return "book";
        }
        try {
            Booking created = bookingService.createBooking(req);
            ra.addFlashAttribute("successMessage", "Booking confirmed! Your tracking ID is " + created.getBookingCode());
            return "redirect:/booking/" + created.getBookingCode();
        } catch (BusinessException | ResourceNotFoundException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            populateBookingModel(model, req);
            return "book";
        }
    }

    @GetMapping("/booking/{code}")
    public String confirmation(@PathVariable String code, Model model) {
        try {
            model.addAttribute("booking", bookingService.getByCode(code));
            return "booking-confirmation";
        } catch (ResourceNotFoundException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "track";
        }
    }

    @GetMapping("/booking/{code}/invoice")
    public String invoice(@PathVariable String code, Model model) {
        model.addAttribute("booking", bookingService.getByCode(code));
        return "invoice";
    }

    @GetMapping("/track")
    public String track(@RequestParam(required = false) String code,
                        @RequestParam(required = false) String phone,
                        Model model) {
        model.addAttribute("searchCode", code);
        model.addAttribute("searchPhone", phone);
        if (code != null && !code.isBlank() && phone != null && !phone.isBlank()) {
            try {
                model.addAttribute("booking", bookingService.trackBooking(code, phone));
            } catch (ResourceNotFoundException ex) {
                model.addAttribute("errorMessage", ex.getMessage());
            }
        }
        return "track";
    }

    private void populateBookingModel(Model model, BookingRequest req) {
        model.addAttribute("bookingRequest", req);
        model.addAttribute("services", catalogService.getActiveServices(null, null));
        model.addAttribute("branches", catalogService.getActiveBranches());
        model.addAttribute("localities", locationService.getLocalities());
        model.addAttribute("vehicleTypes", VehicleType.values());
        model.addAttribute("serviceModes", ServiceMode.values());
        model.addAttribute("urgencyLevels", UrgencyLevel.values());
        model.addAttribute("timeSlots", TIME_SLOTS);
    }
}
