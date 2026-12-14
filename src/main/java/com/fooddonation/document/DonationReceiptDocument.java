package com.fooddonation.document;

import com.fooddonation.model.receipt.DonationReceipt;

/** DON-10: the receipt for one accepted donation. (owner: Resha) */
public class DonationReceiptDocument extends DocumentGenerator {
    private final DonationReceipt receipt;

    public DonationReceiptDocument(DonationReceipt receipt) {
        this.receipt = receipt;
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
