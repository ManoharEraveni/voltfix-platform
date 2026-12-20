package com.voltfix.user;

import com.voltfix.service.CatalogService;
import com.voltfix.service.HyderabadLocationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class UserPortalSmokeTest {

    @Autowired
    private CatalogService catalogService;

    @Autowired
    private HyderabadLocationService locationService;

    @Test
    void userPortalContextLoadsAndReadsSharedData() {
        assertTrue(catalogService.getActiveBranches().size() >= 6);
        assertTrue(catalogService.getActiveServices(null, null).size() >= 14);
        assertEquals("HYD-MAD", locationService.findNearestBranch(17.4435, 78.3772).branch().getCode());
    }
}
