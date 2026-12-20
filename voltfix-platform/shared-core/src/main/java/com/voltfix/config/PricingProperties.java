package com.voltfix.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component
@ConfigurationProperties(prefix = "voltfix")
public class PricingProperties {

    private Pricing pricing = new Pricing();
    private Brand brand = new Brand();

    public Pricing getPricing() { return pricing; }
    public void setPricing(Pricing pricing) { this.pricing = pricing; }

    public Brand getBrand() { return brand; }
    public void setBrand(Brand brand) { this.brand = brand; }

    public static class Pricing {
        private BigDecimal baseDoorstepFee = new BigDecimal("149");
        private double freeDistanceKm = 3.0;
        private BigDecimal perKmRate = new BigDecimal("15");
        private double maxServiceRadiusKm = 35.0;
        private BigDecimal gstRate = new BigDecimal("0.18");
        private BigDecimal expressSurcharge = new BigDecimal("199");

        public BigDecimal getBaseDoorstepFee() { return baseDoorstepFee; }
        public void setBaseDoorstepFee(BigDecimal baseDoorstepFee) { this.baseDoorstepFee = baseDoorstepFee; }

        public double getFreeDistanceKm() { return freeDistanceKm; }
        public void setFreeDistanceKm(double freeDistanceKm) { this.freeDistanceKm = freeDistanceKm; }

        public BigDecimal getPerKmRate() { return perKmRate; }
        public void setPerKmRate(BigDecimal perKmRate) { this.perKmRate = perKmRate; }

        public double getMaxServiceRadiusKm() { return maxServiceRadiusKm; }
        public void setMaxServiceRadiusKm(double maxServiceRadiusKm) { this.maxServiceRadiusKm = maxServiceRadiusKm; }

        public BigDecimal getGstRate() { return gstRate; }
        public void setGstRate(BigDecimal gstRate) { this.gstRate = gstRate; }

        public BigDecimal getExpressSurcharge() { return expressSurcharge; }
        public void setExpressSurcharge(BigDecimal expressSurcharge) { this.expressSurcharge = expressSurcharge; }
    }

    public static class Brand {
        private String name = "VoltFix Hyderabad";
        private String supportPhone = "+91 90001 23456";
        private String whatsapp = "919000123456";
        private String email = "support@voltfixhyd.in";

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getSupportPhone() { return supportPhone; }
        public void setSupportPhone(String supportPhone) { this.supportPhone = supportPhone; }

        public String getWhatsapp() { return whatsapp; }
        public void setWhatsapp(String whatsapp) { this.whatsapp = whatsapp; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
    }
}
