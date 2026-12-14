package com.fooddonation.controller;

import com.fooddonation.service.BeneficiaryService;

/** Beneficiaries page (BEN-1..4 · Owner: Resha). Placeholder until the screen is built. */
public class BeneficiariesController implements Refreshable {
    private final BeneficiaryService beneficiaries;
    private final Session session;

    public BeneficiariesController(BeneficiaryService beneficiaries, Session session) {
        this.beneficiaries = beneficiaries;
        this.session = session;
    }

    @Override
    public void refresh() {
        // TODO Phase 2 (Resha): load the page's data
    }
}
