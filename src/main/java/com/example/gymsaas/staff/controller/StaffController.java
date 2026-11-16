package com.example.gymsaas.staff.controller;

import com.example.gymsaas.common.api.ApiRes;
import com.example.gymsaas.common.security.AppAuthenticationToken;
import com.example.gymsaas.common.security.CurrentUser;
import com.example.gymsaas.staff.dto.req.AssignRoleRequest;
import com.example.gymsaas.staff.dto.req.OnboardStaffRequest;
import com.example.gymsaas.staff.dto.res.StaffResponse;
import com.example.gymsaas.staff.service.StaffService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/staff")
public class StaffController {

    private final StaffService staffService;

    public StaffController(StaffService staffService) {
        this.staffService = staffService;
    }

    @PostMapping
    @PreAuthorize("hasAuthority('STAFF_ONBOARD')")
    public ResponseEntity<ApiRes<StaffResponse>> onboard(@Valid @RequestBody OnboardStaffRequest request,
                                                         Authentication authentication) {
        StaffResponse response = staffService.onboard(request, caller(authentication), isAdmin(authentication));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiRes.success("Staff member onboarded", response));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('STAFF_ONBOARD')")
    public ApiRes<List<StaffResponse>> list() {
        return ApiRes.success("Staff list", staffService.listStaff());
    }

    @PutMapping("/{userId}/role")
    @PreAuthorize("hasAuthority('ROLE_ASSIGN')")
    public ApiRes<StaffResponse> assignRole(@PathVariable UUID userId,
                                            @Valid @RequestBody AssignRoleRequest request,
                                            Authentication authentication) {
        StaffResponse response = staffService.assignRole(userId, request, caller(authentication), isAdmin(authentication));
        return ApiRes.success("Role updated", response);
    }

    private CurrentUser caller(Authentication authentication) {
        return ((AppAuthenticationToken) authentication).getCurrentUser();
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }
}