package com.voltfix.admin.controller;

import com.voltfix.dto.MechanicJobUpdateRequest;
import com.voltfix.entity.BookingStatus;
import com.voltfix.entity.PaymentStatus;
import com.voltfix.entity.UserAccount;
import com.voltfix.exception.BusinessException;
import com.voltfix.exception.ResourceNotFoundException;
import com.voltfix.repository.UserAccountRepository;
import com.voltfix.service.BookingService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/mechanic")
public class MechanicController {

    private final BookingService bookingService;
    private final UserAccountRepository userAccountRepository;

    public MechanicController(BookingService bookingService,
                              UserAccountRepository userAccountRepository) {
        this.bookingService = bookingService;
        this.userAccountRepository = userAccountRepository;
    }

    @GetMapping
    public String dashboard(Authentication authentication, Model model) {
        UserAccount currentUser = userAccountRepository.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Account not found."));
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("bookings", bookingService.getBookingsForMechanic(currentUser));
        model.addAttribute("statuses", BookingStatus.values());
        model.addAttribute("paymentStatuses", PaymentStatus.values());
        return "mechanic/dashboard";
    }

    @PostMapping("/jobs/{id}/update")
    public String updateJob(@PathVariable Long id,
                            @ModelAttribute MechanicJobUpdateRequest req,
                            Authentication authentication,
                            RedirectAttributes ra) {
        try {
            UserAccount currentUser = userAccountRepository.findByEmailIgnoreCase(authentication.getName())
                    .orElseThrow(() -> new ResourceNotFoundException("Account not found."));
            bookingService.updateByMechanic(id, currentUser, req);
            ra.addFlashAttribute("successMessage", "Job updated and invoice recalculated.");
        } catch (BusinessException | ResourceNotFoundException ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/mechanic";
    }
}
