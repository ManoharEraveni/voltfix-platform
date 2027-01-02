package com.voltfix.user.controller;

import com.voltfix.config.PricingProperties;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class UserModelAdvice {
    private final PricingProperties pricingProperties;

    public UserModelAdvice(PricingProperties pricingProperties) {
        this.pricingProperties = pricingProperties;
    }

    @ModelAttribute("brand")
    public PricingProperties.Brand brand() {
        return pricingProperties.getBrand();
    }

    @ModelAttribute("pricingRules")
    public PricingProperties.Pricing pricingRules() {
        return pricingProperties.getPricing();
    }
}
