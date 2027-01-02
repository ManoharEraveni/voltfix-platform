package com.voltfix.admin.controller;

import com.voltfix.dto.FuelEmergencyStatusRequest;
import com.voltfix.dto.FuelEmergencyView;
import com.voltfix.entity.UserAccount;
import com.voltfix.exception.ResourceNotFoundException;
import com.voltfix.repository.UserAccountRepository;
import com.voltfix.service.PetrolBunkService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/petrol/jobs")
public class PetrolBunkMemberController {
    private final PetrolBunkService service;
    private final UserAccountRepository users;

    public PetrolBunkMemberController(PetrolBunkService service, UserAccountRepository users) {
        this.service = service;
        this.users = users;
    }

    @GetMapping
    public List<FuelEmergencyView> jobs(Authentication auth) {
        return service.getMemberRequests(currentUser(auth));
    }

    @PostMapping("/{id}/accept")
    public FuelEmergencyView accept(Authentication auth, @PathVariable Long id) {
        return service.acceptRequest(id, currentUser(auth));
    }

    @PutMapping("/{id}/status")
    public FuelEmergencyView updateStatus(Authentication auth, @PathVariable Long id,
                                          @Valid @RequestBody FuelEmergencyStatusRequest request) {
        return service.updateRequest(id, request, currentUser(auth));
    }

    private UserAccount currentUser(Authentication auth) {
        return users.findByEmailIgnoreCase(auth.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Account not found."));
    }
}
