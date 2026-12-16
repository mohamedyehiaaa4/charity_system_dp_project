package com.fooddonation.payment;

import com.fooddonation.model.payment.PaymentDetails;
import com.fooddonation.model.payment.PaymentMethod;
import com.fooddonation.model.payment.PaymentResult;
import com.fooddonation.payment.external.CheckClearingService;
import com.fooddonation.payment.external.ClearanceSlip;

import java.math.BigDecimal;

/**
 * Adapter pattern, the Adapter (owner: Wael). Makes the check clearing service (double amounts,
 * answers with a slip) look like our PaymentGateway.
 */
public class CheckPaymentAdapter implements PaymentGateway {
    private final CheckClearingService checkClearingService;

    public CheckPaymentAdapter(CheckClearingService checkClearingService) {
        this.checkClearingService = checkClearingService;
    }

    @Override
    public PaymentMethod method() {
        return PaymentMethod.CHECK;
    }

    @Override
    public PaymentResult pay(BigDecimal amount, PaymentDetails details) {
        // the service wants a double, and answers with a slip instead of our PaymentResult
        ClearanceSlip slip = checkClearingService.submit(details.getCheckNumber(), details.getBankName(),
                amount.doubleValue());
        return new PaymentResult(slip.isCleared(), slip.getSlipId(), slip.getNote());
    }
}
