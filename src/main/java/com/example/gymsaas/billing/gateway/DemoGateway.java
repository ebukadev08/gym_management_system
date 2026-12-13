package com.example.gymsaas.billing.gateway;

import com.example.gymsaas.billing.enums.PaymentStatus;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Pretend payments. No real money. Switched on by payment.gateway=demo. */
@Component
@ConditionalOnProperty(name = "payment.gateway", havingValue = "demo", matchIfMissing = true)
public class DemoGateway implements PaymentGateway {

    // Remembers what each payment should do. It is lost when the app restarts, which is fine for a demo.
    private final Map<String, PaymentStatus> outcomes = new ConcurrentHashMap<>();

    @Override
    public String providerName() {
        return "DEMO";
    }

    @Override
    public PaymentInitResult initialize(PaymentInitRequest request) {
        outcomes.put(request.reference(), request.simulateFailure() ? PaymentStatus.FAILED : PaymentStatus.SUCCESS);
        return new PaymentInitResult(request.reference(), "https://demo-pay.example/checkout/" + request.reference());
    }

    @Override
    public PaymentVerifyResult verify(String reference) {
        PaymentStatus status = outcomes.getOrDefault(reference, PaymentStatus.PENDING);
        return new PaymentVerifyResult(status, "Demo payment " + status.name().toLowerCase());
    }
}