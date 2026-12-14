package com.fooddonation.model.payment;

/** What a payment gateway answers, in our own terms. */
public record PaymentResult(boolean successful, String reference, String message) {
}
