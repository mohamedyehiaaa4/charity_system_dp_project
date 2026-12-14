package com.fooddonation.payment;

import com.fooddonation.model.payment.PaymentDetails;
import com.fooddonation.model.payment.PaymentMethod;
import com.fooddonation.model.payment.PaymentResult;
import com.fooddonation.payment.external.FakeBankApi;

import java.math.BigDecimal;

/** Adapter (owner: Wael). Adapts the bank API (cards, cents, exceptions) to PaymentGateway. */
public class OnlinePaymentAdapter implements PaymentGateway {
    private final FakeBankApi fakeBankApi;

    public OnlinePaymentAdapter(FakeBankApi fakeBankApi) {
        this.fakeBankApi = fakeBankApi;
    }

    @Override
    public PaymentMethod method() {
        throw new UnsupportedOperationException("TODO Phase 2 (Wael)");
    }

    @Override
    public PaymentResult pay(BigDecimal amount, PaymentDetails details) {
        throw new UnsupportedOperationException("TODO Phase 2 (Wael)");
    }
}
