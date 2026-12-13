package com.example.gymsaas.billing.dto.req;

/** simulateFailure is for the demo gateway only. A real gateway ignores it. */
public record StartPaymentRequest(Boolean simulateFailure) {
}