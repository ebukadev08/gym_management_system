package com.example.gymsaas.billing.service.serviceImpl;

import com.example.gymsaas.billing.dto.res.PaymentResponse;
import com.example.gymsaas.billing.dto.req.StartPaymentRequest;
import com.example.gymsaas.billing.entity.MembershipPlan;
import com.example.gymsaas.billing.entity.Payment;
import com.example.gymsaas.billing.entity.Subscription;
import com.example.gymsaas.billing.enums.PaymentStatus;
import com.example.gymsaas.billing.enums.SubscriptionStatus;
import com.example.gymsaas.billing.gateway.PaymentGateway;
import com.example.gymsaas.billing.gateway.PaymentInitRequest;
import com.example.gymsaas.billing.gateway.PaymentInitResult;
import com.example.gymsaas.billing.gateway.PaymentVerifyResult;
import com.example.gymsaas.billing.repository.PaymentRepository;
import com.example.gymsaas.billing.repository.SubscriptionRepository;
import com.example.gymsaas.billing.service.PaymentService;
import com.example.gymsaas.billing.service.SubscriptionService;
import com.example.gymsaas.common.exception.ApiException;
import com.example.gymsaas.common.security.CurrentUser;
import com.example.gymsaas.identity.entity.User;
import com.example.gymsaas.member.entity.Member;
import com.example.gymsaas.member.repository.MemberRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final MemberRepository memberRepository;
    private final SubscriptionService subscriptionService;
    private final PaymentGateway paymentGateway;

    public PaymentServiceImpl(PaymentRepository paymentRepository,
                              SubscriptionRepository subscriptionRepository,
                              MemberRepository memberRepository,
                              SubscriptionService subscriptionService,
                              PaymentGateway paymentGateway) {
        this.paymentRepository = paymentRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.memberRepository = memberRepository;
        this.subscriptionService = subscriptionService;
        this.paymentGateway = paymentGateway;
    }

    @Override
    @Transactional
    public PaymentResponse start(UUID subscriptionId, StartPaymentRequest request, CurrentUser caller) {
        Member member = findMember(caller);

        Subscription subscription = subscriptionRepository.findById(subscriptionId)
                .filter(s -> s.getMember().getId().equals(member.getId()))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Subscription not found"));

        if (subscription.getStatus() != SubscriptionStatus.PENDING) {
            throw new ApiException(HttpStatus.CONFLICT, "Only a pending subscription can be paid for");
        }

        // An earlier unfinished attempt is closed, so the member is never stuck
        for (Payment old : paymentRepository.findBySubscriptionId(subscriptionId)) {
            if (old.getStatus() == PaymentStatus.PENDING) {
                old.setStatus(PaymentStatus.FAILED);
            }
        }

        // The amount and currency come from the plan, never from the request
        MembershipPlan plan = subscription.getMembershipPlan();

        Payment payment = new Payment();
        payment.setSubscription(subscription);
        payment.setProvider(paymentGateway.providerName());
        payment.setAmount(plan.getPrice());
        payment.setCurrencyCode(plan.getCurrencyCode());
        payment.setReference("PAY-" + UUID.randomUUID());
        payment = paymentRepository.save(payment);

        boolean simulateFailure = request != null && Boolean.TRUE.equals(request.simulateFailure());
        PaymentInitResult init = paymentGateway.initialize(new PaymentInitRequest(
                payment.getReference(), payment.getAmount(), payment.getCurrencyCode(),
                member.getUser().getEmail(), simulateFailure));

        return toResponse(payment, init.checkoutUrl());
    }

    @Override
    @Transactional
    public PaymentResponse verify(String reference, CurrentUser caller) {
        Member member = findMember(caller);

        Payment payment = paymentRepository.findByReference(reference)
                .filter(p -> p.getSubscription().getMember().getId().equals(member.getId()))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Payment not found"));

        // Already finished: just return it, so repeating this call is harmless
        if (payment.getStatus() != PaymentStatus.PENDING) {
            return toResponse(payment, null);
        }

        PaymentVerifyResult result = paymentGateway.verify(reference);

        if (result.status() == PaymentStatus.SUCCESS) {
            payment.setStatus(PaymentStatus.SUCCESS);
            payment.setPaidAt(Instant.now());
            subscriptionService.activate(payment.getSubscription().getId());   // PENDING to ACTIVE
        } else if (result.status() == PaymentStatus.FAILED) {
            payment.setStatus(PaymentStatus.FAILED);
        }
        // If the gateway still says PENDING, nothing changes

        return toResponse(payment, null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponse> mine(CurrentUser caller) {
        Member member = findMember(caller);
        return paymentRepository.findBySubscriptionMemberId(member.getId()).stream()
                .sorted(newestFirst())
                .map(p -> toResponse(p, null))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponse> listAll() {
        return paymentRepository.findAll().stream()
                .sorted(newestFirst())
                .map(p -> toResponse(p, null))
                .toList();
    }

    // ----- helpers -----

    private Member findMember(CurrentUser caller) {
        return memberRepository.findByUserId(caller.userId())
                .orElseThrow(() -> new ApiException(HttpStatus.FORBIDDEN, "Only members can make payments"));
    }

    private Comparator<Payment> newestFirst() {
        return Comparator.comparing(Payment::getId).reversed();   // replace with a created-at column later
    }

    private PaymentResponse toResponse(Payment payment, String checkoutUrl) {
        Subscription subscription = payment.getSubscription();
        User user = subscription.getMember().getUser();
        return new PaymentResponse(
                payment.getId(),
                payment.getReference(),
                subscription.getId(),
                subscription.getMembershipPlan().getName(),
                user.getFirstName() + " " + user.getLastName(),
                payment.getAmount(),
                payment.getCurrencyCode(),
                payment.getProvider(),
                payment.getStatus().name(),
                payment.getPaidAt(),
                checkoutUrl);
    }
}