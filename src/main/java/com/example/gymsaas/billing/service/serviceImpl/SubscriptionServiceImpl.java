package com.example.gymsaas.billing.service.serviceImpl;

import com.example.gymsaas.billing.dto.res.SubscriptionResponse;
import com.example.gymsaas.billing.entity.MembershipPlan;
import com.example.gymsaas.billing.entity.Subscription;
import com.example.gymsaas.billing.enums.SubscriptionStatus;
import com.example.gymsaas.billing.repository.MembershipPlanRepository;
import com.example.gymsaas.billing.repository.SubscriptionRepository;
import com.example.gymsaas.billing.service.SubscriptionService;
import com.example.gymsaas.common.exception.ApiException;
import com.example.gymsaas.common.security.CurrentUser;
import com.example.gymsaas.identity.entity.User;
import com.example.gymsaas.member.entity.Member;
import com.example.gymsaas.member.repository.MemberRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class SubscriptionServiceImpl implements SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final MembershipPlanRepository planRepository;
    private final MemberRepository memberRepository;

    public SubscriptionServiceImpl(SubscriptionRepository subscriptionRepository,
                                   MembershipPlanRepository planRepository,
                                   MemberRepository memberRepository) {
        this.subscriptionRepository = subscriptionRepository;
        this.planRepository = planRepository;
        this.memberRepository = memberRepository;
    }

    @Override
    @Transactional
    public SubscriptionResponse subscribe(UUID planId, CurrentUser caller) {
        Member member = findMember(caller);

        MembershipPlan plan = planRepository.findById(planId)
                .filter(MembershipPlan::isActive)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Plan not found"));

        boolean hasLive = subscriptionRepository.findByMemberId(member.getId()).stream()
                .anyMatch(this::isLive);
        if (hasLive) {
            throw new ApiException(HttpStatus.CONFLICT, "You already have an active or pending subscription");
        }

        // Starts as PENDING. It becomes ACTIVE when the payment succeeds.
        Subscription subscription = new Subscription();
        subscription.setMember(member);
        subscription.setMembershipPlan(plan);
        return toResponse(subscriptionRepository.save(subscription));
    }

    @Override
    @Transactional
    public SubscriptionResponse cancel(UUID subscriptionId, CurrentUser caller) {
        Member member = findMember(caller);

        Subscription subscription = subscriptionRepository.findById(subscriptionId)
                .filter(s -> s.getMember().getId().equals(member.getId()))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Subscription not found"));

        if (subscription.getStatus() != SubscriptionStatus.PENDING) {
            throw new ApiException(HttpStatus.CONFLICT, "Only a pending subscription can be cancelled");
        }
        subscription.setStatus(SubscriptionStatus.CANCELLED);
        return toResponse(subscription);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubscriptionResponse> mine(CurrentUser caller) {
        Member member = findMember(caller);
        return subscriptionRepository.findByMemberId(member.getId()).stream()
                .sorted(newestFirst())
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubscriptionResponse> listAll() {
        return subscriptionRepository.findAll().stream()
                .sorted(newestFirst())
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public SubscriptionResponse activate(UUID subscriptionId) {
        Subscription subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Subscription not found"));

        if (subscription.getStatus() != SubscriptionStatus.PENDING) {
            throw new ApiException(HttpStatus.CONFLICT, "Only a pending subscription can be activated");
        }

        LocalDate today = LocalDate.now();
        subscription.setStatus(SubscriptionStatus.ACTIVE);
        subscription.setStartsOn(today);
        subscription.setEndsOn(today.plusDays(subscription.getMembershipPlan().getDurationDays()));
        return toResponse(subscription);
    }

    // ----- helpers -----

    private Member findMember(CurrentUser caller) {
        return memberRepository.findByUserId(caller.userId())
                .orElseThrow(() -> new ApiException(HttpStatus.FORBIDDEN, "Only members can have subscriptions"));
    }

    // Pending, or active and not yet past its end date
    private boolean isLive(Subscription subscription) {
        if (subscription.getStatus() == SubscriptionStatus.PENDING) {
            return true;
        }
        return subscription.getStatus() == SubscriptionStatus.ACTIVE
                && subscription.getEndsOn() != null
                && !subscription.getEndsOn().isBefore(LocalDate.now());
    }

    // Pending ones (no start date yet) first, then the newest
    private Comparator<Subscription> newestFirst() {
        return Comparator.comparing(Subscription::getStartsOn,
                Comparator.nullsFirst(Comparator.<LocalDate>reverseOrder()));
    }

    private SubscriptionResponse toResponse(Subscription subscription) {
        MembershipPlan plan = subscription.getMembershipPlan();
        User user = subscription.getMember().getUser();

        // An ACTIVE subscription past its end date is shown as EXPIRED
        String status = subscription.getStatus().name();
        if (subscription.getStatus() == SubscriptionStatus.ACTIVE
                && subscription.getEndsOn() != null
                && subscription.getEndsOn().isBefore(LocalDate.now())) {
            status = "EXPIRED";
        }

        return new SubscriptionResponse(
                subscription.getId(),
                subscription.getMember().getId(),
                user.getFirstName() + " " + user.getLastName(),
                plan.getId(),
                plan.getName(),
                plan.getPrice(),
                plan.getCurrencyCode(),
                status,
                subscription.getStartsOn(),
                subscription.getEndsOn());
    }
}