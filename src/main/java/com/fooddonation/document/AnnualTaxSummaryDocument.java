package com.fooddonation.document;

import com.fooddonation.model.receipt.AnnualDonationSummary;

/** DON-10: a donor's yearly summary for tax purposes. (owner: Resha) */
public class AnnualTaxSummaryDocument extends DocumentGenerator {
    private final AnnualDonationSummary summary;

    public AnnualTaxSummaryDocument(AnnualDonationSummary summary) {
        this.summary = summary;
    }

    @Override
    protected String title() {
        throw new UnsupportedOperationException("TODO Phase 2 (Resha)");
    }

    @Override
    protected String body() {
        throw new UnsupportedOperationException("TODO Phase 2 (Resha)");
    }
}
