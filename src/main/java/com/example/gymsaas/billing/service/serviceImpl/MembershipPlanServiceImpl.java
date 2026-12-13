package com.example.gymsaas.billing.service.serviceImpl;

import com.example.gymsaas.billing.dto.req.PlanRequest;
import com.example.gymsaas.billing.dto.res.PlanResponse;
import com.example.gymsaas.billing.entity.MembershipPlan;
import com.example.gymsaas.billing.repository.CurrencyRepository;
import com.example.gymsaas.billing.repository.MembershipPlanRepository;
import com.example.gymsaas.billing.service.MembershipPlanService;
import com.example.gymsaas.common.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class MembershipPlanServiceImpl implements MembershipPlanService {

    private final MembershipPlanRepository planRepository;
    private final CurrencyRepository currencyRepository;

    public MembershipPlanServiceImpl(MembershipPlanRepository planRepository,
                                     CurrencyRepository currencyRepository) {
        this.planRepository = planRepository;
        this.currencyRepository = currencyRepository;
    }

    @Override
    @Transactional
    public PlanResponse create(PlanRequest request) {
        String name = request.name().trim();
        checkNameIsFree(name, null);

        MembershipPlan plan = new MembershipPlan();
        apply(plan, request, name);
        return toResponse(planRepository.save(plan));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PlanResponse> list(boolean canManage) {
        // Admins see every plan. Everyone else sees only the plans that are on sale.
        List<MembershipPlan> plans = canManage ? planRepository.findAll() : planRepository.findByActiveTrue();
        return plans.stream()
                .sorted(Comparator.comparing(MembershipPlan::getName, String.CASE_INSENSITIVE_ORDER))
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PlanResponse get(UUID id, boolean canManage) {
        MembershipPlan plan = find(id);
        if (!canManage && !plan.isActive()) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Plan not found");
        }
        return toResponse(plan);
    }

    @Override
    @Transactional
    public PlanResponse update(UUID id, PlanRequest request) {
        MembershipPlan plan = find(id);
        String name = request.name().trim();
        checkNameIsFree(name, plan.getId());

        // Existing subscriptions are not affected by a price change
        apply(plan, request, name);
        return toResponse(plan);   // saved automatically when the transaction ends
    }

    @Override
    @Transactional
    public PlanResponse setActive(UUID id, boolean active) {
        MembershipPlan plan = find(id);
        plan.setActive(active);
        return toResponse(plan);
    }

    // ----- helpers -----

    // findById is limited to the caller's gym by Hibernate, so another gym's plan is "not found"
    private MembershipPlan find(UUID id) {
        return planRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Plan not found"));
    }

    private void apply(MembershipPlan plan, PlanRequest request, String name) {
        String currency = request.currencyCode().trim().toUpperCase();
        if (!currencyRepository.existsById(currency)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Unknown currency: " + currency);
        }
        plan.setName(name);
        plan.setPrice(request.price());
        plan.setCurrencyCode(currency);
        plan.setDurationDays(request.durationDays());
    }

    private void checkNameIsFree(String name, UUID ownId) {
        planRepository.findByNameIgnoreCase(name)
                .filter(other -> !other.getId().equals(ownId))
                .ifPresent(other -> {
                    throw new ApiException(HttpStatus.CONFLICT, "A plan with this name already exists");
                });
    }

    private PlanResponse toResponse(MembershipPlan plan) {
        return new PlanResponse(plan.getId(), plan.getName(), plan.getPrice(),
                plan.getCurrencyCode(), plan.getDurationDays(), plan.isActive());
    }
}