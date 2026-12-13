package com.example.gymsaas.billing.service;

import com.example.gymsaas.billing.dto.res.PaymentResponse;
import com.example.gymsaas.billing.dto.req.StartPaymentRequest;
import com.example.gymsaas.common.security.CurrentUser;

import java.util.List;
import java.util.UUID;

public interface PaymentService {

    PaymentResponse start(UUID subscriptionId, StartPaymentRequest request, CurrentUser caller);

    PaymentResponse verify(String reference, CurrentUser caller);

    List<PaymentResponse> mine(CurrentUser caller);

    List<PaymentResponse> listAll();
}