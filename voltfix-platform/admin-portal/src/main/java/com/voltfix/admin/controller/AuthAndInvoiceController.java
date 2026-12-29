package com.voltfix.admin.controller;

import com.voltfix.entity.Role;
import com.voltfix.entity.UserAccount;
import com.voltfix.repository.UserAccountRepository;
import com.voltfix.service.BookingService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class AuthAndInvoiceController {

    private final BookingService bookingService;
    private final UserAccountRepository userAccountRepository;

    public AuthAndInvoiceController(BookingService bookingService,
                                    UserAccountRepository userAccountRepository) {
        this.bookingService = bookingService;
        this.userAccountRepository = userAccountRepository;
    }

    @GetMapping("/")
    public String home(Authentication authentication) {
        if (authentication == null) return "redirect:/login";
        UserAccount user = userAccountRepository.findByEmailIgnoreCase(authentication.getName()).orElse(null);
        if (user == null) return "redirect:/login";
        if (user.getRole() == Role.ADMIN) return "redirect:/#/dashboard";
        if (user.getRole() == Role.HUB_MANAGER) return "redirect:/#/hub";
        return "redirect:/#/mechanic";
    }

    @GetMapping("/login")
    public String login() {
        return "forward:/index.html";
    }

    @GetMapping("/booking/{code}/invoice")
    public String invoice(@PathVariable String code, Model model) {
        model.addAttribute("booking", bookingService.getByCode(code));
        return "invoice";
    }
}
