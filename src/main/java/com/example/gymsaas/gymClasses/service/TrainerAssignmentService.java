package com.example.gymsaas.gymClasses.service;

import com.example.gymsaas.gymClasses.dto.req.AssignTrainerRequest;
import com.example.gymsaas.gymClasses.dto.res.TrainerAssignmentResponse;
import com.example.gymsaas.gymClasses.dto.res.TrainerResponse;

import java.util.List;
import java.util.UUID;

public interface TrainerAssignmentService {

    TrainerAssignmentResponse assign(UUID sessionId, AssignTrainerRequest request);

    TrainerAssignmentResponse unassign(UUID sessionId, UUID trainerId);

    List<TrainerAssignmentResponse> listAssigned(UUID sessionId);

    List<TrainerResponse> listTrainers();
}