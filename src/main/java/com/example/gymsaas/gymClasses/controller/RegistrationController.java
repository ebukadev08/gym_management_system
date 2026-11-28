package com.example.gymsaas.gymClasses.controller;

import com.example.gymsaas.common.api.ApiRes;
import com.example.gymsaas.common.security.AppAuthenticationToken;
import com.example.gymsaas.common.security.CurrentUser;
import com.example.gymsaas.gymClasses.dto.res.RegistrationResponse;
import com.example.gymsaas.gymClasses.service.RegistrationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
public class RegistrationController {

    private final RegistrationService registrationService;

    public RegistrationController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    // A member registers themselves
    @PostMapping("/api/sessions/{sessionId}/registrations")
    @PreAuthorize("hasAuthority('CLASS_REGISTER')")
    public ResponseEntity<ApiRes<RegistrationResponse>> register(@PathVariable UUID sessionId,
                                                                 Authentication authentication) {
        RegistrationResponse response = registrationService.register(sessionId, caller(authentication));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiRes.success("You are registered for this session", response));
    }

    // A member cancels their own registration
    @DeleteMapping("/api/sessions/{sessionId}/registrations")
    @PreAuthorize("hasAuthority('CLASS_REGISTER')")
    public ApiRes<RegistrationResponse> cancel(@PathVariable UUID sessionId, Authentication authentication) {
        return ApiRes.success("Registration cancelled", registrationService.cancel(sessionId, caller(authentication)));
    }

    // A member sees their own registrations
    @GetMapping("/api/registrations/me")
    @PreAuthorize("hasAuthority('CLASS_REGISTER')")
    public ApiRes<List<RegistrationResponse>> myRegistrations(Authentication authentication) {
        return ApiRes.success("My registrations", registrationService.myRegistrations(caller(authentication)));
    }

    // Staff see who is registered for a session
    @GetMapping("/api/sessions/{sessionId}/registrations")
    @PreAuthorize("hasAuthority('MEMBER_VIEW')")
    public ApiRes<List<RegistrationResponse>> sessionRegistrations(@PathVariable UUID sessionId) {
        return ApiRes.success("Session registrations", registrationService.sessionRegistrations(sessionId));
    }

    private CurrentUser caller(Authentication authentication) {
        return ((AppAuthenticationToken) authentication).getCurrentUser();
    }
}