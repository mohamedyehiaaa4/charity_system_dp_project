package com.fooddonation.persistence;

import com.fooddonation.model.payment.Payment;
import java.util.List;

/** payments table. (owner: Wael) */
public class PaymentRepository {
    private final DatabaseConnection db;

    public PaymentRepository(DatabaseConnection db) {
        this.db = db;
    }

    public Payment save(Payment payment) {
        throw new UnsupportedOperationException("TODO Phase 2 (Wael)");
    }

    public List<Payment> findByDonation(long donationId) {
        throw new UnsupportedOperationException("TODO Phase 2 (Wael)");
    }

    public List<Payment> findAll() {
        throw new UnsupportedOperationException("TODO Phase 2 (Wael)");
    }
}
