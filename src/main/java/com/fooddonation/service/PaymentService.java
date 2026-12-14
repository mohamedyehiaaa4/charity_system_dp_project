package com.fooddonation.service;

import com.fooddonation.model.donation.MoneyDonation;
import com.fooddonation.model.payment.Payment;
import com.fooddonation.model.payment.PaymentDetails;
import com.fooddonation.model.payment.PaymentMethod;
import com.fooddonation.model.user.User;
import com.fooddonation.payment.PaymentGateway;
import com.fooddonation.persistence.PaymentRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;
import java.util.Map;

/** PAY-1: pays money donations through the PaymentGateway for the chosen method. (owner: Wael) */
public class PaymentService {
    private final PaymentRepository payments;
    private final Map<PaymentMethod, PaymentGateway> gateways;
    private final Clock clock;

    public PaymentService(PaymentRepository payments, Map<PaymentMethod, PaymentGateway> gateways, Clock clock) {
        this.payments = payments;
        this.gateways = gateways;
        this.clock = clock;
    }

    /** Records the payment whether it succeeds or not. */
    public Payment pay(User caller, MoneyDonation donation, PaymentDetails details) {
        throw new UnsupportedOperationException("TODO Phase 2 (Wael)");
    }

    public List<Payment> getPayments(User caller, long donationId) {
        throw new UnsupportedOperationException("TODO Phase 2 (Wael)");
    }

    public List<Payment> getAllPayments(User caller) {
        throw new UnsupportedOperationException("TODO Phase 2 (Wael)");
    }

    /** Sum of successful payments, for the coordinator dashboard. */
    public BigDecimal totalReceived() {
        throw new UnsupportedOperationException("TODO Phase 2 (Wael)");
    }
}
