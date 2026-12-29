package com.voltfix.admin.controller;

import com.voltfix.dto.PetrolBunkCreateRequest;
import com.voltfix.dto.PetrolBunkMemberRequest;
import com.voltfix.entity.PetrolBunk;
import com.voltfix.entity.Role;
import com.voltfix.entity.UserAccount;
import com.voltfix.service.PetrolBunkService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/petrol-bunks")
public class PetrolBunkAdminController {
    private final PetrolBunkService service;

    public PetrolBunkAdminController(PetrolBunkService service) { this.service = service; }

    @GetMapping
    public List<PetrolBunkView> list() {
        return service.getAllBunks().stream().map(this::view).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PetrolBunkView create(@Valid @RequestBody PetrolBunkCreateRequest request) {
        return view(service.createBunk(request));
    }

    @PostMapping("/{id}/members")
    @ResponseStatus(HttpStatus.CREATED)
    public MemberView addMember(@PathVariable Long id, @Valid @RequestBody PetrolBunkMemberRequest request) {
        return MemberView.from(service.addMember(id, request));
    }

    private PetrolBunkView view(PetrolBunk bunk) {
        return new PetrolBunkView(bunk, service.getMembers(bunk.getId()).stream().map(MemberView::from).toList());
    }

    public record PetrolBunkView(PetrolBunk petrolBunk, List<MemberView> members) {}
    public record MemberView(Long id, String fullName, String email, String phone, boolean active) {
        static MemberView from(UserAccount user) {
            return new MemberView(user.getId(), user.getFullName(), user.getEmail(), user.getPhone(), user.isActive());
        }
    }
}
