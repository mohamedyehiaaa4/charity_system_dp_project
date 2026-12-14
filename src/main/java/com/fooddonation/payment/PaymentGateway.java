package com.fooddonation.payment;

import com.fooddonation.model.payment.PaymentDetails;
import com.fooddonation.model.payment.PaymentMethod;
import com.fooddonation.model.payment.PaymentResult;

import java.math.BigDecimal;

/** Adapter pattern, the Target (owner: Wael): the one payment interface the rest of Kheir uses. */
public interface PaymentGateway {

    PaymentMethod method();

    PaymentResult pay(BigDecimal amount, PaymentDetails details);
}
