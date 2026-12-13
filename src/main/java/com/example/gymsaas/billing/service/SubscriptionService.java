package com.example.gymsaas.billing.service;

import com.example.gymsaas.billing.dto.res.SubscriptionResponse;
import com.example.gymsaas.common.security.CurrentUser;

import java.util.List;
import java.util.UUID;

public interface SubscriptionService {

    SubscriptionResponse subscribe(UUID planId, CurrentUser caller);

    SubscriptionResponse cancel(UUID subscriptionId, CurrentUser caller);

    List<SubscriptionResponse> mine(CurrentUser caller);

    List<SubscriptionResponse> listAll();

    /** PENDING to ACTIVE. The payment service will call this when a payment succeeds. */
    SubscriptionResponse activate(UUID subscriptionId);
}