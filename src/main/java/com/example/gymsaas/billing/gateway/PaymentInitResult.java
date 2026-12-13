package com.example.gymsaas.billing.gateway;

public record PaymentInitResult(String reference, String checkoutUrl) {
}