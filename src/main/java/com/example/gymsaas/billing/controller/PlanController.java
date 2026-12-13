package com.example.gymsaas.billing.controller;

import com.example.gymsaas.billing.dto.req.PlanRequest;
import com.example.gymsaas.billing.dto.res.PlanResponse;
import com.example.gymsaas.billing.dto.req.PlanStatusRequest;
import com.example.gymsaas.billing.service.MembershipPlanService;
import com.example.gymsaas.common.api.ApiRes;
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
@RequestMapping("/api/plans")
public class PlanController {

    private final MembershipPlanService planService;

    public PlanController(MembershipPlanService planService) {
        this.planService = planService;
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PLAN_MANAGE')")
    public ResponseEntity<ApiRes<PlanResponse>> create(@Valid @RequestBody PlanRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiRes.success("Plan created", planService.create(request)));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('PLAN_VIEW')")
    public ApiRes<List<PlanResponse>> list(Authentication authentication) {
        return ApiRes.success("Plans", planService.list(canManage(authentication)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('PLAN_VIEW')")
    public ApiRes<PlanResponse> get(@PathVariable UUID id, Authentication authentication) {
        return ApiRes.success("Plan", planService.get(id, canManage(authentication)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('PLAN_MANAGE')")
    public ApiRes<PlanResponse> update(@PathVariable UUID id, @Valid @RequestBody PlanRequest request) {
        return ApiRes.success("Plan updated", planService.update(id, request));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAuthority('PLAN_MANAGE')")
    public ApiRes<PlanResponse> setStatus(@PathVariable UUID id, @Valid @RequestBody PlanStatusRequest request) {
        return ApiRes.success("Plan status updated", planService.setActive(id, request.active()));
    }

    private boolean canManage(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("PLAN_MANAGE"));
    }
}