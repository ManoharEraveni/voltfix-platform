package com.voltfix.admin.config;

import com.voltfix.config.PricingProperties;
import com.voltfix.entity.UserAccount;
import com.voltfix.repository.UserAccountRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class AdminModelAdvice {

    private final PricingProperties pricingProperties;
    private final UserAccountRepository userAccountRepository;

    @Value("${voltfix.user-portal-url:http://localhost:8080}")
    private String userPortalUrl;

    public AdminModelAdvice(PricingProperties pricingProperties,
                            UserAccountRepository userAccountRepository) {
        this.pricingProperties = pricingProperties;
        this.userAccountRepository = userAccountRepository;
    }

    @ModelAttribute("brand")
    public PricingProperties.Brand brand() {
        return pricingProperties.getBrand();
    }

    @ModelAttribute("userPortalUrl")
    public String userPortalUrl() {
        return userPortalUrl;
    }

    @ModelAttribute("loggedInUser")
    public UserAccount loggedInUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) return null;
        return userAccountRepository.findByEmailIgnoreCase(authentication.getName()).orElse(null);
    }
}
