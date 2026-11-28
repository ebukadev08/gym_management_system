package com.example.gymsaas.gymClasses.service;

import com.example.gymsaas.common.security.CurrentUser;
import com.example.gymsaas.gymClasses.dto.res.RegistrationResponse;

import java.util.List;
import java.util.UUID;

public interface RegistrationService {

    RegistrationResponse register(UUID sessionId, CurrentUser caller);

    RegistrationResponse cancel(UUID sessionId, CurrentUser caller);

    List<RegistrationResponse> myRegistrations(CurrentUser caller);

    List<RegistrationResponse> sessionRegistrations(UUID sessionId);
}