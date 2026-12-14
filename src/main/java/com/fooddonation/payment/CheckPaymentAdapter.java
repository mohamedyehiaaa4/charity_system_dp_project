package com.fooddonation.payment;

import com.fooddonation.model.payment.PaymentDetails;
import com.fooddonation.model.payment.PaymentMethod;
import com.fooddonation.model.payment.PaymentResult;
import com.fooddonation.payment.external.CheckClearingService;

import java.math.BigDecimal;

/** Adapter (owner: Wael). Adapts the check clearing service (slips) to PaymentGateway. */
public class CheckPaymentAdapter implements PaymentGateway {
    private final CheckClearingService checkClearingService;

    public CheckPaymentAdapter(CheckClearingService checkClearingService) {
        this.checkClearingService = checkClearingService;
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
