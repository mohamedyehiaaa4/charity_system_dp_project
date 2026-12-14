package com.fooddonation.controller;

import com.fooddonation.service.PaymentService;

/** Payments page (PAY-1 · Owner: Wael). Placeholder until the screen is built. */
public class PaymentsController implements Refreshable {
    private final PaymentService payments;
    private final Session session;

    public PaymentsController(PaymentService payments, Session session) {
        this.payments = payments;
        this.session = session;
    }

    @Override
    public void refresh() {
        // TODO Phase 2 (Wael): load the page's data
    }
}
