package com.example.gymsaas.gymClasses.controller;

import com.example.gymsaas.common.api.ApiRes;
import com.example.gymsaas.gymClasses.dto.req.AssignTrainerRequest;
import com.example.gymsaas.gymClasses.dto.res.TrainerAssignmentResponse;
import com.example.gymsaas.gymClasses.dto.res.TrainerResponse;
import com.example.gymsaas.gymClasses.service.TrainerAssignmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
public class TrainerAssignmentController {

    private final TrainerAssignmentService trainerAssignmentService;

    public TrainerAssignmentController(TrainerAssignmentService trainerAssignmentService) {
        this.trainerAssignmentService = trainerAssignmentService;
    }

    @GetMapping("/api/trainers")
    @PreAuthorize("hasAuthority('TRAINER_ASSIGN')")
    public ApiRes<List<TrainerResponse>> listTrainers() {
        return ApiRes.success("Trainers", trainerAssignmentService.listTrainers());
    }

    @PostMapping("/api/sessions/{sessionId}/trainers")
    @PreAuthorize("hasAuthority('TRAINER_ASSIGN')")
    public ResponseEntity<ApiRes<TrainerAssignmentResponse>> assign(@PathVariable UUID sessionId,
                                                                    @Valid @RequestBody AssignTrainerRequest request) {
        TrainerAssignmentResponse response = trainerAssignmentService.assign(sessionId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiRes.success("Trainer assigned", response));
    }

    @DeleteMapping("/api/sessions/{sessionId}/trainers/{trainerId}")
    @PreAuthorize("hasAuthority('TRAINER_ASSIGN')")
    public ApiRes<TrainerAssignmentResponse> unassign(@PathVariable UUID sessionId,
                                                      @PathVariable UUID trainerId) {
        return ApiRes.success("Trainer unassigned", trainerAssignmentService.unassign(sessionId, trainerId));
    }

    @GetMapping("/api/sessions/{sessionId}/trainers")
    @PreAuthorize("hasAuthority('CLASS_VIEW')")
    public ApiRes<List<TrainerAssignmentResponse>> listAssigned(@PathVariable UUID sessionId) {
        return ApiRes.success("Assigned trainers", trainerAssignmentService.listAssigned(sessionId));
    }
}