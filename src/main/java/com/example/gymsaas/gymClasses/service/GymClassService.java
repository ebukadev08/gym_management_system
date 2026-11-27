package com.example.gymsaas.gymClasses.service;

import java.util.List;
import java.util.UUID;

import com.example.gymsaas.common.security.CurrentUser;
import com.example.gymsaas.gymClasses.dto.req.GymClassRequest;
import com.example.gymsaas.gymClasses.dto.req.SessionRequest;
import com.example.gymsaas.gymClasses.dto.res.GymClassResponse;
import com.example.gymsaas.gymClasses.dto.res.SessionResponse;

public interface GymClassService {
    GymClassResponse createClass(GymClassRequest request, CurrentUser caller);
    List<GymClassResponse> listClasses();
    GymClassResponse getClass(UUID classId);
    GymClassResponse updateClass(UUID classId, GymClassRequest request);
    SessionResponse createSession(UUID classId, SessionRequest request);
    List<SessionResponse> listSessions(UUID classId);
    SessionResponse cancelSession(UUID sessionId);

}
