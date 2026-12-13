package com.example.gymsaas.billing.controller;

import com.example.gymsaas.billing.dto.res.SubscriptionResponse;
import com.example.gymsaas.billing.service.SubscriptionService;
import com.example.gymsaas.common.api.ApiRes;
import com.example.gymsaas.common.security.AppAuthenticationToken;
import com.example.gymsaas.common.security.CurrentUser;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    public SubscriptionController(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    // A member picks a plan. The subscription starts as PENDING.
    @PostMapping("/api/plans/{planId}/subscribe")
    @PreAuthorize("hasAuthority('SUBSCRIBE')")
    public ResponseEntity<ApiRes<SubscriptionResponse>> subscribe(@PathVariable UUID planId,
                                                                  Authentication authentication) {
        SubscriptionResponse response = subscriptionService.subscribe(planId, caller(authentication));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiRes.success("Subscription created. Payment is required to activate it", response));
    }

    @GetMapping("/api/subscriptions/me")
    @PreAuthorize("hasAuthority('SUBSCRIBE')")
    public ApiRes<List<SubscriptionResponse>> mine(Authentication authentication) {
        return ApiRes.success("My subscriptions", subscriptionService.mine(caller(authentication)));
    }

    @PutMapping("/api/subscriptions/{id}/cancel")
    @PreAuthorize("hasAuthority('SUBSCRIBE')")
    public ApiRes<SubscriptionResponse> cancel(@PathVariable UUID id, Authentication authentication) {
        return ApiRes.success("Subscription cancelled", subscriptionService.cancel(id, caller(authentication)));
    }

    // Staff see every subscription in their gym
    @GetMapping("/api/subscriptions")
    @PreAuthorize("hasAuthority('MEMBER_VIEW')")
    public ApiRes<List<SubscriptionResponse>> listAll() {
        return ApiRes.success("Subscriptions", subscriptionService.listAll());
    }

    // TEMPORARY: lets you test PENDING to ACTIVE before payments exist.
    // Delete this endpoint when the payment service calls activate() itself.
    @PutMapping("/api/subscriptions/{id}/activate")
    @PreAuthorize("hasAuthority('PLAN_MANAGE')")
    public ApiRes<SubscriptionResponse> activate(@PathVariable UUID id) {
        return ApiRes.success("Subscription activated", subscriptionService.activate(id));
    }

    private CurrentUser caller(Authentication authentication) {
        return ((AppAuthenticationToken) authentication).getCurrentUser();
    }
}