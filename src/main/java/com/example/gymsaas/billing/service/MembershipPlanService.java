package com.example.gymsaas.billing.service;

import com.example.gymsaas.billing.dto.req.PlanRequest;
import com.example.gymsaas.billing.dto.res.PlanResponse;

import java.util.List;
import java.util.UUID;

public interface MembershipPlanService {

    PlanResponse create(PlanRequest request);

    List<PlanResponse> list(boolean canManage);

    PlanResponse get(UUID id, boolean canManage);

    PlanResponse update(UUID id, PlanRequest request);

    PlanResponse setActive(UUID id, boolean active);
}