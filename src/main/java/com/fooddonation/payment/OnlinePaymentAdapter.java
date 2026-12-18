package com.fooddonation.payment;

import com.fooddonation.model.payment.PaymentDetails;
import com.fooddonation.model.payment.PaymentMethod;
import com.fooddonation.model.payment.PaymentResult;
import com.fooddonation.payment.external.BankDeclinedException;
import com.fooddonation.payment.external.FakeBankApi;

import java.math.BigDecimal;

/**
 * Adapter pattern. Makes the bank API (card tokens, amounts in cents,
 * exceptions on failure) look like our PaymentGateway.
 */
public class OnlinePaymentAdapter implements PaymentGateway {
    private final FakeBankApi fakeBankApi;

    public OnlinePaymentAdapter(FakeBankApi fakeBankApi) {
        this.fakeBankApi = fakeBankApi;
    }

    @Override
    public PaymentMethod method() {
        return PaymentMethod.ONLINE;
    }

    @Override
    public PaymentResult pay(BigDecimal amount, PaymentDetails details) {
        try {
            // the bank wants a token instead of the card number
            String token = fakeBankApi.tokenize(details.getCardNumber());
            // the bank wants whole cents: cents = amount × 100, so 250.50 -> 25050
            BigDecimal hundred = BigDecimal.valueOf(100);
            BigDecimal result = amount.multiply(hundred);
            long cents = result.longValue();
            String transactionId = fakeBankApi.chargeCents(token, cents);
            return new PaymentResult(true, transactionId, "Paid");
        } catch (BankDeclinedException e) {
            // the bank throws when it refuses; we answer with a failed result instead
            return new PaymentResult(false, null, e.getMessage());
        }
    }
}
