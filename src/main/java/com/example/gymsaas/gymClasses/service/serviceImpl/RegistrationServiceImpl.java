package com.example.gymsaas.gymClasses.service.serviceImpl;

import com.example.gymsaas.common.exception.ApiException;
import com.example.gymsaas.common.security.CurrentUser;
import com.example.gymsaas.gymClasses.dto.res.RegistrationResponse;
import com.example.gymsaas.gymClasses.entity.ClassRegistration;
import com.example.gymsaas.gymClasses.entity.ClassSession;
import com.example.gymsaas.gymClasses.enums.RegistrationStatus;
import com.example.gymsaas.gymClasses.enums.SessionStatus;
import com.example.gymsaas.gymClasses.repository.ClassRegistrationRepository;
import com.example.gymsaas.gymClasses.repository.ClassSessionRepository;
import com.example.gymsaas.gymClasses.service.RegistrationService;
import com.example.gymsaas.identity.entity.User;
import com.example.gymsaas.member.entity.Member;
import com.example.gymsaas.member.repository.MemberRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class RegistrationServiceImpl implements RegistrationService {

    private final ClassRegistrationRepository registrationRepository;
    private final ClassSessionRepository sessionRepository;
    private final MemberRepository memberRepository;

    public RegistrationServiceImpl(ClassRegistrationRepository registrationRepository,
                                   ClassSessionRepository sessionRepository,
                                   MemberRepository memberRepository) {
        this.registrationRepository = registrationRepository;
        this.sessionRepository = sessionRepository;
        this.memberRepository = memberRepository;
    }

    @Override
    @Transactional
    public RegistrationResponse register(UUID sessionId, CurrentUser caller) {
        Member member = findMember(caller);

        // Locks the session while we check, so two people can't take the last spot together
        ClassSession session = sessionRepository.findByIdForUpdate(sessionId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Session not found"));

        if (session.getStatus() != SessionStatus.SCHEDULED || !session.getStartsAt().isAfter(Instant.now())) {
            throw new ApiException(HttpStatus.CONFLICT, "Registration is closed for this session");
        }

        // No duplicates
        Optional<ClassRegistration> existing =
                registrationRepository.findByMemberIdAndClassSessionId(member.getId(), sessionId);
        if (existing.isPresent() && existing.get().getStatus() != RegistrationStatus.CANCELLED) {
            throw new ApiException(HttpStatus.CONFLICT, "You are already registered for this session");
        }

        // Capacity check
        long taken = registrationRepository.countByClassSessionIdAndStatus(sessionId, RegistrationStatus.REGISTERED);
        Integer capacity = session.getGymClass().getCapacity();
        if (capacity != null && taken >= capacity) {
            throw new ApiException(HttpStatus.CONFLICT, "This session is full");
        }

        // A cancelled registration is reused, because the table allows only one row per member and session
        ClassRegistration registration = existing.orElseGet(ClassRegistration::new);
        registration.setMember(member);
        registration.setClassSession(session);
        registration.setStatus(RegistrationStatus.REGISTERED);
        registration.setRegisteredAt(Instant.now());
        return toResponse(registrationRepository.save(registration));
    }

    @Override
    @Transactional
    public RegistrationResponse cancel(UUID sessionId, CurrentUser caller) {
        Member member = findMember(caller);

        ClassRegistration registration = registrationRepository
                .findByMemberIdAndClassSessionId(member.getId(), sessionId)
                .filter(r -> r.getStatus() == RegistrationStatus.REGISTERED)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "You are not registered for this session"));

        if (!registration.getClassSession().getStartsAt().isAfter(Instant.now())) {
            throw new ApiException(HttpStatus.CONFLICT, "A session that has started cannot be cancelled");
        }

        registration.setStatus(RegistrationStatus.CANCELLED);
        return toResponse(registration);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RegistrationResponse> myRegistrations(CurrentUser caller) {
        Member member = findMember(caller);
        return registrationRepository.findByMemberId(member.getId()).stream()
                .sorted(Comparator.comparing((ClassRegistration r) -> r.getClassSession().getStartsAt()))
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<RegistrationResponse> sessionRegistrations(UUID sessionId) {
        sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Session not found"));
        return registrationRepository.findByClassSessionIdAndStatus(sessionId, RegistrationStatus.REGISTERED)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // ----- helpers -----

    private Member findMember(CurrentUser caller) {
        return memberRepository.findByUserId(caller.userId())
                .orElseThrow(() -> new ApiException(HttpStatus.FORBIDDEN, "Only members can register for classes"));
    }

    private RegistrationResponse toResponse(ClassRegistration registration) {
        ClassSession session = registration.getClassSession();
        User user = registration.getMember().getUser();
        return new RegistrationResponse(
                registration.getId(),
                session.getId(),
                session.getGymClass().getName(),
                session.getStartsAt(),
                registration.getMember().getId(),
                user.getFirstName() + " " + user.getLastName(),
                registration.getStatus().name(),
                registration.getRegisteredAt());
    }
}