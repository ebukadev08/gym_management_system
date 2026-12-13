package com.example.gymsaas.billing.gateway;

import com.example.gymsaas.billing.enums.PaymentStatus;

/** Uses OUR status values, so a provider's own words never leave its gateway class. */
public record PaymentVerifyResult(PaymentStatus status, String message) {
}