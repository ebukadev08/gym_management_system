package com.example.gymsaas.billing.gateway;

/**
 * The rest of the app only knows this interface.
 * DemoGateway is one implementation. PaystackGateway will be another.
 */
public interface PaymentGateway {

    /** Saved on every payment, for example DEMO or PAYSTACK. */
    String providerName();

    PaymentInitResult initialize(PaymentInitRequest request);

    PaymentVerifyResult verify(String reference);
}