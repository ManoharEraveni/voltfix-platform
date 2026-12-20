package com.voltfix.admin.controller;

import com.voltfix.dto.HubCreateRequest;
import com.voltfix.dto.MechanicCreateRequest;
import com.voltfix.entity.*;
import com.voltfix.exception.BusinessException;
import com.voltfix.exception.ResourceNotFoundException;
import com.voltfix.service.BookingService;
import com.voltfix.service.CatalogService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin")
public class SuperAdminController {

    private final BookingService bookingService;
    private final CatalogService catalogService;

    public SuperAdminController(BookingService bookingService, CatalogService catalogService) {
        this.bookingService = bookingService;
        this.catalogService = catalogService;
    }

    @GetMapping
    public String dashboard(@RequestParam(required = false) BookingStatus status,
                            @RequestParam(required = false) Long branchId,
                            Model model) {
        model.addAttribute("stats", bookingService.getDashboardStats());
        model.addAttribute("bookings", bookingService.getAllBookings(status, branchId));
        model.addAttribute("branches", catalogService.getAllBranches());
        model.addAttribute("mechanics", catalogService.getAllMechanics());
        model.addAttribute("statuses", BookingStatus.values());
        model.addAttribute("paymentStatuses", PaymentStatus.values());
        model.addAttribute("selectedStatus", status);
        model.addAttribute("selectedBranchId", branchId);
        return "admin/dashboard";
    }

    @PostMapping("/bookings/{id}/assign")
    public String assignBooking(@PathVariable Long id,
                                @RequestParam(required = false) Long mechanicId,
                                @RequestParam(required = false) BookingStatus status,
                                @RequestParam(required = false) PaymentStatus paymentStatus,
                                RedirectAttributes ra) {
        try {
            bookingService.assignMechanic(id, mechanicId, status, paymentStatus, null);
            ra.addFlashAttribute("successMessage", "Booking updated — visible live on User Portal.");
        } catch (BusinessException | ResourceNotFoundException ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin";
    }

    // --- Hubs + Dedicated Hub Logins ---
    @GetMapping("/hubs")
    public String hubs(Model model) {
        List<Branch> branches = catalogService.getAllBranches();
        Map<Long, UserAccount> managerMap = new HashMap<>();
        for (Branch b : branches) {
            catalogService.getHubManagerForBranch(b.getId()).ifPresent(m -> managerMap.put(b.getId(), m));
        }
        model.addAttribute("branches", branches);
        model.addAttribute("managerMap", managerMap);
        model.addAttribute("newHub", new HubCreateRequest());
        return "admin/hubs";
    }

    @PostMapping("/hubs")
    public String createHub(@Valid @ModelAttribute("newHub") HubCreateRequest req,
                            BindingResult result,
                            Model model,
                            RedirectAttributes ra) {
        if (result.hasErrors()) {
            List<Branch> branches = catalogService.getAllBranches();
            Map<Long, UserAccount> managerMap = new HashMap<>();
            for (Branch b : branches) {
                catalogService.getHubManagerForBranch(b.getId()).ifPresent(m -> managerMap.put(b.getId(), m));
            }
            model.addAttribute("branches", branches);
            model.addAttribute("managerMap", managerMap);
            return "admin/hubs";
        }
        try {
            Branch created = catalogService.createHubWithLogin(req);
            ra.addFlashAttribute("successMessage",
                    "Hub '" + created.getName() + "' and its login (" + req.getManagerEmail() + ") created! Visible immediately on User Portal.");
        } catch (BusinessException ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/hubs";
    }

    @GetMapping("/hubs/{id}/edit")
    public String editHubForm(@PathVariable Long id, Model model) {
        model.addAttribute("hub", catalogService.getBranchById(id));
        model.addAttribute("hubManager", catalogService.getHubManagerForBranch(id).orElse(null));
        return "admin/hub-edit";
    }

    @PostMapping("/hubs/{id}/edit")
    public String updateHub(@PathVariable Long id,
                            @ModelAttribute Branch form,
                            RedirectAttributes ra) {
        catalogService.updateBranch(id, form);
        ra.addFlashAttribute("successMessage", "Hub details updated — synced immediately to User Portal.");
        return "redirect:/admin/hubs";
    }

    @PostMapping("/hubs/{id}/toggle")
    public String toggleHub(@PathVariable Long id, RedirectAttributes ra) {
        catalogService.toggleBranchStatus(id);
        ra.addFlashAttribute("successMessage", "Hub active status updated.");
        return "redirect:/admin/hubs";
    }

    @PostMapping("/hubs/logins/{userId}/reset-password")
    public String resetHubPassword(@PathVariable Long userId,
                                   @RequestParam String newPassword,
                                   RedirectAttributes ra) {
        try {
            catalogService.resetUserPassword(userId, newPassword);
            ra.addFlashAttribute("successMessage", "Hub login password updated.");
        } catch (BusinessException ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/hubs";
    }

    @GetMapping("/hubs/{id}/services")
    public String hubServices(@PathVariable Long id, Model model) {
        model.addAttribute("hub", catalogService.getBranchById(id));
        model.addAttribute("offerings", catalogService.getHubServiceViews(id, false));
        model.addAttribute("formAction", "/admin/hubs/" + id + "/services/save");
        model.addAttribute("isAdminView", true);
        return "hub/services";
    }

    @PostMapping("/hubs/{id}/services/save")
    public String saveHubService(@PathVariable Long id,
                                 @RequestParam Long serviceId,
                                 @RequestParam(required = false) BigDecimal customPrice,
                                 @RequestParam(defaultValue = "false") boolean available,
                                 RedirectAttributes ra) {
        catalogService.saveHubServiceOffering(id, serviceId, customPrice, available);
        ra.addFlashAttribute("successMessage", "Hub service & repair rate saved — now live on User Portal!");
        return "redirect:/admin/hubs/" + id + "/services";
    }

    // --- Global Services & Repair Rates ---
    @GetMapping("/services")
    public String services(Model model) {
        model.addAttribute("services", catalogService.getAllServices());
        model.addAttribute("newService", new RepairService());
        model.addAttribute("categories", ServiceCategory.values());
        model.addAttribute("vehicleTypes", VehicleType.values());
        return "admin/services";
    }

    @PostMapping("/services")
    public String createService(@Valid @ModelAttribute("newService") RepairService service,
                                BindingResult result,
                                Model model,
                                RedirectAttributes ra) {
        if (result.hasErrors()) {
            model.addAttribute("services", catalogService.getAllServices());
            model.addAttribute("categories", ServiceCategory.values());
            model.addAttribute("vehicleTypes", VehicleType.values());
            return "admin/services";
        }
        try {
            catalogService.saveService(service);
            ra.addFlashAttribute("successMessage", "Service '" + service.getName() + "' added — now visible across all hubs on User Portal!");
        } catch (BusinessException ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/services";
    }

    @GetMapping("/services/{id}/edit")
    public String editServiceForm(@PathVariable Long id, Model model) {
        model.addAttribute("service", catalogService.getServiceById(id));
        model.addAttribute("categories", ServiceCategory.values());
        model.addAttribute("vehicleTypes", VehicleType.values());
        return "admin/service-edit";
    }

    @PostMapping("/services/{id}/edit")
    public String updateService(@PathVariable Long id,
                                @ModelAttribute RepairService form,
                                RedirectAttributes ra) {
        catalogService.updateService(id, form);
        ra.addFlashAttribute("successMessage", "Service & repair rate updated — immediately visible on User Portal!");
        return "redirect:/admin/services";
    }

    @PostMapping("/services/{id}/toggle")
    public String toggleService(@PathVariable Long id, RedirectAttributes ra) {
        catalogService.toggleServiceStatus(id);
        ra.addFlashAttribute("successMessage", "Service visibility updated.");
        return "redirect:/admin/services";
    }

    // --- Mechanics ---
    @GetMapping("/mechanics")
    public String mechanics(Model model) {
        model.addAttribute("mechanics", catalogService.getAllMechanics());
        model.addAttribute("branches", catalogService.getAllBranches());
        model.addAttribute("newMechanic", new MechanicCreateRequest());
        return "admin/mechanics";
    }

    @PostMapping("/mechanics")
    public String createMechanic(@Valid @ModelAttribute("newMechanic") MechanicCreateRequest req,
                                 BindingResult result,
                                 Model model,
                                 RedirectAttributes ra) {
        if (result.hasErrors()) {
            model.addAttribute("mechanics", catalogService.getAllMechanics());
            model.addAttribute("branches", catalogService.getAllBranches());
            return "admin/mechanics";
        }
        try {
            catalogService.createMechanic(req);
            ra.addFlashAttribute("successMessage", "Field mechanic account created.");
        } catch (BusinessException ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/mechanics";
    }

    @PostMapping("/mechanics/{id}/toggle-active")
    public String toggleMechanic(@PathVariable Long id, RedirectAttributes ra) {
        catalogService.toggleMechanicActive(id);
        ra.addFlashAttribute("successMessage", "Mechanic status updated.");
        return "redirect:/admin/mechanics";
    }
}
