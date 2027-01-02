package com.voltfix.admin.controller;

import com.voltfix.dto.MechanicCreateRequest;
import com.voltfix.entity.*;
import com.voltfix.exception.BusinessException;
import com.voltfix.exception.ResourceNotFoundException;
import com.voltfix.repository.UserAccountRepository;
import com.voltfix.service.BookingService;
import com.voltfix.service.CatalogService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/hub")
public class HubManagerController {

    private final BookingService bookingService;
    private final CatalogService catalogService;
    private final UserAccountRepository userAccountRepository;

    public HubManagerController(BookingService bookingService,
                                CatalogService catalogService,
                                UserAccountRepository userAccountRepository) {
        this.bookingService = bookingService;
        this.catalogService = catalogService;
        this.userAccountRepository = userAccountRepository;
    }

    private UserAccount currentUser(Authentication auth) {
        return userAccountRepository.findByEmailIgnoreCase(auth.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Logged-in hub account not found."));
    }

    private Branch resolveHub(Authentication auth) {
        UserAccount user = currentUser(auth);
        if (user.getBranch() == null) {
            throw new BusinessException("No hub is assigned to this account. Contact Super Admin.");
        }
        return user.getBranch();
    }

    @GetMapping
    public String hubDashboard(Authentication auth,
                               @RequestParam(required = false) BookingStatus status,
                               Model model) {
        Branch hub = resolveHub(auth);
        model.addAttribute("hub", hub);
        model.addAttribute("stats", bookingService.getHubDashboardStats(hub.getId()));
        model.addAttribute("bookings", bookingService.getAllBookings(status, hub.getId()));
        model.addAttribute("mechanics", catalogService.getActiveMechanicsForBranch(hub.getId()));
        model.addAttribute("statuses", BookingStatus.values());
        model.addAttribute("paymentStatuses", PaymentStatus.values());
        model.addAttribute("selectedStatus", status);
        return "hub/dashboard";
    }

    @PostMapping("/bookings/{id}/assign")
    public String assignMechanic(@PathVariable Long id,
                                 @RequestParam(required = false) Long mechanicId,
                                 @RequestParam(required = false) BookingStatus status,
                                 @RequestParam(required = false) PaymentStatus paymentStatus,
                                 Authentication auth,
                                 RedirectAttributes ra) {
        Branch hub = resolveHub(auth);
        try {
            bookingService.assignMechanic(id, mechanicId, status, paymentStatus, hub.getId());
            ra.addFlashAttribute("successMessage", "Hub booking updated!");
        } catch (BusinessException | ResourceNotFoundException ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/hub";
    }

    @GetMapping("/services")
    public String hubServices(Authentication auth, Model model) {
        Branch hub = resolveHub(auth);
        model.addAttribute("hub", hub);
        model.addAttribute("offerings", catalogService.getHubServiceViews(hub.getId(), false));
        model.addAttribute("formAction", "/hub/services/save");
        model.addAttribute("isAdminView", false);
        return "hub/services";
    }

    @PostMapping("/services/save")
    public String saveHubService(@RequestParam Long serviceId,
                                 @RequestParam(required = false) BigDecimal customPrice,
                                 @RequestParam(defaultValue = "false") boolean available,
                                 Authentication auth,
                                 RedirectAttributes ra) {
        Branch hub = resolveHub(auth);
        catalogService.saveHubServiceOffering(hub.getId(), serviceId, customPrice, available);
        ra.addFlashAttribute("successMessage",
                "Updated service availability & rate for " + hub.getName() + " — live on User Portal now!");
        return "redirect:/hub/services";
    }

    @GetMapping("/mechanics")
    public String hubMechanics(Authentication auth, Model model) {
        Branch hub = resolveHub(auth);
        model.addAttribute("hub", hub);
        model.addAttribute("mechanics", catalogService.getMechanicsForBranch(hub.getId()));
        MechanicCreateRequest req = new MechanicCreateRequest();
        req.setBranchId(hub.getId());
        model.addAttribute("newMechanic", req);
        return "hub/mechanics";
    }

    @PostMapping("/mechanics")
    public String createHubMechanic(@ModelAttribute("newMechanic") MechanicCreateRequest req,
                                    Authentication auth,
                                    RedirectAttributes ra) {
        Branch hub = resolveHub(auth);
        req.setBranchId(hub.getId()); // strictly lock to this hub
        try {
            catalogService.createMechanic(req);
            ra.addFlashAttribute("successMessage", "Mechanic added to " + hub.getName() + ".");
        } catch (BusinessException ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/hub/mechanics";
    }
}
