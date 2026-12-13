package com.example.gymsaas.billing.controller;

import com.example.gymsaas.billing.dto.res.PaymentResponse;
import com.example.gymsaas.billing.dto.req.StartPaymentRequest;
import com.example.gymsaas.billing.service.PaymentService;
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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // A member starts paying for their pending subscription
    @PostMapping("/api/subscriptions/{subscriptionId}/payments")
    @PreAuthorize("hasAuthority('PAYMENT_MAKE')")
    public ResponseEntity<ApiRes<PaymentResponse>> start(@PathVariable UUID subscriptionId,
                                                         @RequestBody(required = false) StartPaymentRequest request,
                                                         Authentication authentication) {
        PaymentResponse response = paymentService.start(subscriptionId, request, caller(authentication));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiRes.success("Payment started. Complete it, then verify it", response));
    }

    // After checkout, the member confirms the result
    @PostMapping("/api/payments/{reference}/verify")
    @PreAuthorize("hasAuthority('PAYMENT_MAKE')")
    public ApiRes<PaymentResponse> verify(@PathVariable String reference, Authentication authentication) {
        return ApiRes.success("Payment checked", paymentService.verify(reference, caller(authentication)));
    }

    @GetMapping("/api/payments/me")
    @PreAuthorize("hasAuthority('PAYMENT_MAKE')")
    public ApiRes<List<PaymentResponse>> mine(Authentication authentication) {
        return ApiRes.success("My payments", paymentService.mine(caller(authentication)));
    }

    // Staff see every payment in their gym
    @GetMapping("/api/payments")
    @PreAuthorize("hasAuthority('PAYMENT_VIEW')")
    public ApiRes<List<PaymentResponse>> listAll() {
        return ApiRes.success("Payments", paymentService.listAll());
    }

    private CurrentUser caller(Authentication authentication) {
        return ((AppAuthenticationToken) authentication).getCurrentUser();
    }
}