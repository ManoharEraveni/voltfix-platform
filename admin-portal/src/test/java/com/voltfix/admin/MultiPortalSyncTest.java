package com.voltfix.admin;

import com.voltfix.dto.EstimateRequest;
import com.voltfix.dto.EstimateResponse;
import com.voltfix.dto.HubCreateRequest;
import com.voltfix.entity.*;
import com.voltfix.exception.BusinessException;
import com.voltfix.repository.UserAccountRepository;
import com.voltfix.service.CatalogService;
import com.voltfix.service.PricingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class MultiPortalSyncTest {

    @Autowired
    private CatalogService catalogService;

    @Autowired
    private PricingService pricingService;

    @Autowired
    private UserAccountRepository userAccountRepository;

    @Test
    void everySeededHubHasItsOwnLoginAccount() {
        List<Branch> hubs = catalogService.getAllBranches();
        assertTrue(hubs.size() >= 6);
        for (Branch hub : hubs) {
            var manager = catalogService.getHubManagerForBranch(hub.getId());
            assertTrue(manager.isPresent(), "Missing dedicated login for hub: " + hub.getName());
            assertEquals(Role.HUB_MANAGER, manager.get().getRole());
        }
    }

    @Test
    void adminCreatingNewHubWithLoginSyncsImmediately() {
        HubCreateRequest req = new HubCreateRequest();
        req.setCode("HYD-GCH-TEST");
        req.setName("VoltFix Gachibowli Test Hub");
        req.setArea("Gachibowli");
        req.setAddress("Financial District Main Road, Hyderabad");
        req.setPincode("500032");
        req.setPhone("+91 90001 99999");
        req.setWhatsappNumber("919000199999");
        req.setLatitude(17.4401);
        req.setLongitude(78.3489);
        req.setOpenHours("8:00 AM - 9:00 PM");
        req.setManagerName("Gachibowli Manager");
        req.setManagerEmail("gachibowli.test@voltfixhyd.in");
        req.setManagerPassword("hubpass123");

        Branch created = catalogService.createHubWithLogin(req);
        assertNotNull(created.getId());

        // Visible immediately in active branches read by User Portal
        assertTrue(catalogService.getActiveBranches().stream()
                .anyMatch(b -> b.getCode().equals("HYD-GCH-TEST")));

        // Login account created and linked strictly to that hub
        UserAccount login = userAccountRepository.findByEmailIgnoreCase("gachibowli.test@voltfixhyd.in").orElseThrow();
        assertEquals(Role.HUB_MANAGER, login.getRole());
        assertEquals(created.getId(), login.getBranch().getId());
    }

    @Test
    void hubCustomRateAndAvailabilityReflectInPricingEngine() {
        Branch kukatpally = catalogService.getAllBranches().stream()
                .filter(b -> b.getCode().equals("HYD-KPH"))
                .findFirst().orElseThrow();
        RepairService service = catalogService.getActiveServices(VehicleType.EV_SCOOTER, null).get(0);

        // Set custom rate at Kukatpally hub
        catalogService.saveHubServiceOffering(kukatpally.getId(), service.getId(), new BigDecimal("444.00"), true);

        EstimateRequest req = new EstimateRequest();
        req.setBranchId(kukatpally.getId());
        req.setServiceIds(List.of(service.getId()));
        req.setServiceMode(ServiceMode.BRANCH);
        req.setUrgencyLevel(UrgencyLevel.STANDARD);
        req.setAreaName("Kukatpally (KPHB)");

        EstimateResponse res = pricingService.calculateEstimate(req);
        assertEquals(new BigDecimal("444.00"), res.serviceSubtotal());

        // Now disable that service at Kukatpally hub — booking estimate must reject it
        catalogService.saveHubServiceOffering(kukatpally.getId(), service.getId(), null, false);
        assertThrows(BusinessException.class, () -> pricingService.calculateEstimate(req));
    }
}
