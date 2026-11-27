package com.example.gymsaas.gymClasses.controller;

import com.example.gymsaas.common.api.ApiRes;
import com.example.gymsaas.common.security.AppAuthenticationToken;
import com.example.gymsaas.gymClasses.dto.req.GymClassRequest;
import com.example.gymsaas.gymClasses.dto.res.GymClassResponse;
import com.example.gymsaas.gymClasses.dto.req.SessionRequest;
import com.example.gymsaas.gymClasses.dto.res.SessionResponse;
import com.example.gymsaas.gymClasses.service.GymClassService;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
public class GymClassController {

    private final GymClassService gymClassService;

    public GymClassController(GymClassService gymClassService) {
        this.gymClassService = gymClassService;
    }

    // ----- classes -----

    @PostMapping("/api/classes")
    @PreAuthorize("hasAuthority('CLASS_CREATE')")
    public ResponseEntity<ApiRes<com.example.gymsaas.gymClasses.dto.res.GymClassResponse>> createClass(@Valid @RequestBody GymClassRequest request,
                                                                Authentication authentication) {
        AppAuthenticationToken token = (AppAuthenticationToken) authentication;
        GymClassResponse response = gymClassService.createClass(request, token.getCurrentUser());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiRes.success("Class created", response));
    }

    @GetMapping("/api/classes")
    @PreAuthorize("hasAuthority('CLASS_VIEW')")
    public ApiRes<List<GymClassResponse>> listClasses() {
        return ApiRes.success("Classes", gymClassService.listClasses());
    }

    @GetMapping("/api/classes/{classId}")
    @PreAuthorize("hasAuthority('CLASS_VIEW')")
    public ApiRes<GymClassResponse> getClass(@PathVariable UUID classId) {
        return ApiRes.success("Class", gymClassService.getClass(classId));
    }

    @PutMapping("/api/classes/{classId}")
    @PreAuthorize("hasAuthority('CLASS_CREATE')")
    public ApiRes<GymClassResponse> updateClass(@PathVariable UUID classId,
                                                @Valid @RequestBody GymClassRequest request) {
        return ApiRes.success("Class updated", gymClassService.updateClass(classId, request));
    }

    // ----- sessions -----

    @PostMapping("/api/classes/{classId}/sessions")
    @PreAuthorize("hasAuthority('CLASS_CREATE')")
    public ResponseEntity<ApiRes<SessionResponse>> createSession(@PathVariable UUID classId,
                                                                 @Valid @RequestBody SessionRequest request) {
        SessionResponse response = gymClassService.createSession(classId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiRes.success("Session scheduled", response));
    }

    @GetMapping("/api/classes/{classId}/sessions")
    @PreAuthorize("hasAuthority('CLASS_VIEW')")
    public ApiRes<List<SessionResponse>> listSessions(@PathVariable UUID classId) {
        return ApiRes.success("Sessions", gymClassService.listSessions(classId));
    }

    @PutMapping("/api/sessions/{sessionId}/cancel")
    @PreAuthorize("hasAuthority('CLASS_CREATE')")
    public ApiRes<SessionResponse> cancelSession(@PathVariable UUID sessionId) {
        return ApiRes.success("Session cancelled", gymClassService.cancelSession(sessionId));
    }
}