package com.example.gymsaas.gymClasses.service.serviceImpl;

import com.example.gymsaas.common.exception.ApiException;
import com.example.gymsaas.gymClasses.dto.req.AssignTrainerRequest;
import com.example.gymsaas.gymClasses.dto.res.TrainerAssignmentResponse;
import com.example.gymsaas.gymClasses.dto.res.TrainerResponse;
import com.example.gymsaas.gymClasses.entity.ClassSession;
import com.example.gymsaas.gymClasses.entity.TrainerAssignment;
import com.example.gymsaas.gymClasses.enums.SessionStatus;
import com.example.gymsaas.gymClasses.repository.ClassSessionRepository;
import com.example.gymsaas.gymClasses.repository.TrainerAssignmentRepository;
import com.example.gymsaas.gymClasses.service.TrainerAssignmentService;
import com.example.gymsaas.identity.entity.User;
import com.example.gymsaas.staff.entity.Trainer;
import com.example.gymsaas.staff.repository.TrainerRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class TrainerAssignmentServiceImpl implements TrainerAssignmentService {

    private final ClassSessionRepository sessionRepository;
    private final TrainerRepository trainerRepository;
    private final TrainerAssignmentRepository assignmentRepository;

    public TrainerAssignmentServiceImpl(ClassSessionRepository sessionRepository,
                                        TrainerRepository trainerRepository,
                                        TrainerAssignmentRepository assignmentRepository) {
        this.sessionRepository = sessionRepository;
        this.trainerRepository = trainerRepository;
        this.assignmentRepository = assignmentRepository;
    }

    @Override
    @Transactional
    public TrainerAssignmentResponse assign(UUID sessionId, AssignTrainerRequest request) {
        ClassSession session = findSession(sessionId);

        if (session.getStatus() != SessionStatus.SCHEDULED) {
            throw new ApiException(HttpStatus.CONFLICT, "Trainers can only be assigned to a scheduled session");
        }

        Trainer trainer = trainerRepository.findById(request.trainerId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Trainer not found"));

        if (assignmentRepository
                .findByTrainerIdAndClassSessionIdAndUnassignedAtIsNull(trainer.getId(), sessionId).isPresent()) {
            throw new ApiException(HttpStatus.CONFLICT, "This trainer is already assigned to this session");
        }

        TrainerAssignment assignment = new TrainerAssignment();
        assignment.setTrainer(trainer);
        assignment.setClassSession(session);
        return toResponse(assignmentRepository.save(assignment));
    }

    @Override
    @Transactional
    public TrainerAssignmentResponse unassign(UUID sessionId, UUID trainerId) {
        findSession(sessionId);

        TrainerAssignment assignment = assignmentRepository
                .findByTrainerIdAndClassSessionIdAndUnassignedAtIsNull(trainerId, sessionId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "This trainer is not assigned to this session"));

        // The row is kept as history. Only the unassigned time is filled in.
        assignment.setUnassignedAt(Instant.now());
        return toResponse(assignment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrainerAssignmentResponse> listAssigned(UUID sessionId) {
        findSession(sessionId);
        return assignmentRepository.findByClassSessionIdAndUnassignedAtIsNull(sessionId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrainerResponse> listTrainers() {
        return trainerRepository.findAll().stream()
                .map(this::toResponse)
                .sorted(Comparator.comparing(TrainerResponse::lastName, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    // ----- helpers -----

    private ClassSession findSession(UUID sessionId) {
        return sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Session not found"));
    }

    private TrainerAssignmentResponse toResponse(TrainerAssignment assignment) {
        User user = assignment.getTrainer().getUser();
        return new TrainerAssignmentResponse(
                assignment.getId(),
                assignment.getClassSession().getId(),
                assignment.getTrainer().getId(),
                user.getFirstName() + " " + user.getLastName(),
                assignment.getAssignedAt(),
                assignment.getUnassignedAt());
    }

    private TrainerResponse toResponse(Trainer trainer) {
        User user = trainer.getUser();
        return new TrainerResponse(trainer.getId(), user.getId(), user.getFirstName(),
                user.getLastName(), user.getEmail(), trainer.getSpecialization());
    }
}