package com.example.gymsaas.gymClasses.service.serviceImpl;

import com.example.gymsaas.common.exception.ApiException;
import com.example.gymsaas.common.security.CurrentUser;
import com.example.gymsaas.gymClasses.dto.req.GymClassRequest;
import com.example.gymsaas.gymClasses.dto.res.GymClassResponse;
import com.example.gymsaas.gymClasses.dto.req.SessionRequest;
import com.example.gymsaas.gymClasses.dto.res.SessionResponse;
import com.example.gymsaas.gymClasses.entity.ClassSession;
import com.example.gymsaas.gymClasses.entity.GymClass;
import com.example.gymsaas.gymClasses.enums.SessionStatus;
import com.example.gymsaas.gymClasses.repository.ClassSessionRepository;
import com.example.gymsaas.gymClasses.repository.GymClassRepository;
import com.example.gymsaas.gymClasses.service.GymClassService;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class GymClassServiceImpl implements GymClassService {

    private final GymClassRepository gymClassRepository;
    private final ClassSessionRepository sessionRepository;

    public GymClassServiceImpl(GymClassRepository gymClassRepository,
                           ClassSessionRepository sessionRepository) {
        this.gymClassRepository = gymClassRepository;
        this.sessionRepository = sessionRepository;
    }

    // ----- classes -----

    @Transactional
    public GymClassResponse createClass(GymClassRequest request, CurrentUser caller) {
        GymClass gymClass = new GymClass();
        gymClass.setName(request.name().trim());
        gymClass.setDescription(request.description());
        gymClass.setCapacity(request.capacity());
        gymClass.setCreatedBy(caller.userId());
        return toResponse(gymClassRepository.save(gymClass));
    }

    @Transactional(readOnly = true)
    public List<GymClassResponse> listClasses() {
        return gymClassRepository.findAll().stream()
                .sorted(Comparator.comparing(GymClass::getName, String.CASE_INSENSITIVE_ORDER))
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public GymClassResponse getClass(UUID classId) {
        return toResponse(findClass(classId));
    }

    @Transactional
    public GymClassResponse updateClass(UUID classId, GymClassRequest request) {
        GymClass gymClass = findClass(classId);
        gymClass.setName(request.name().trim());
        gymClass.setDescription(request.description());
        gymClass.setCapacity(request.capacity());
        return toResponse(gymClass);   // saved automatically when the transaction ends
    }

    // ----- sessions -----

    @Transactional
    public SessionResponse createSession(UUID classId, SessionRequest request) {
        GymClass gymClass = findClass(classId);

        if (!request.endsAt().isAfter(request.startsAt())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "End time must be after the start time");
        }

        ClassSession session = new ClassSession();
        session.setGymClass(gymClass);
        session.setStartsAt(request.startsAt());
        session.setEndsAt(request.endsAt());
        session.setLocation(request.location());
        return toResponse(sessionRepository.save(session));
    }

    @Transactional(readOnly = true)
    public List<SessionResponse> listSessions(UUID classId) {
        findClass(classId);   // gives a 404 if the class is not in this gym
        return sessionRepository.findByGymClassId(classId).stream()
                .sorted(Comparator.comparing(ClassSession::getStartsAt))
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public SessionResponse cancelSession(UUID sessionId) {
        ClassSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Session not found"));

        if (session.getStatus() != SessionStatus.SCHEDULED) {
            throw new ApiException(HttpStatus.CONFLICT, "Only a scheduled session can be cancelled");
        }
        session.setStatus(SessionStatus.CANCELLED);
        return toResponse(session);
    }

    // ----- helpers -----

    // findById is limited to the caller's gym by Hibernate, so another gym's class is "not found"
    private GymClass findClass(UUID classId) {
        return gymClassRepository.findById(classId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Class not found"));
    }

    private GymClassResponse toResponse(GymClass gymClass) {
        return new GymClassResponse(gymClass.getId(), gymClass.getName(),
                gymClass.getDescription(), gymClass.getCapacity());
    }

    private SessionResponse toResponse(ClassSession session) {
        GymClass gymClass = session.getGymClass();
        return new SessionResponse(session.getId(), gymClass.getId(), gymClass.getName(),
                session.getStartsAt(), session.getEndsAt(), session.getLocation(),
                session.getStatus().name());
    }
}