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
        return "Donation receipt " + receipt.getReceiptNumber();
    }

    @Override
    protected String body() {
        String given = receipt.getAmount() != null
                ? "Amount: " + receipt.getAmount().toPlainString()
                : "Item: " + receipt.getItem();
        return "Issued: " + receipt.getIssuedAt().format(DATE_TIME) + "\n"
                + "Donor: " + person(receipt.getDonor()) + "\n"
                + "Donation #" + receipt.getDonationId() + " on " + receipt.getDonatedAt().format(DATE)
                + ": " + receipt.getDescription() + "\n"
                + given + "\n"
                + "Status: " + receipt.getStatus();
    }

    @Override
    protected String footer() {
        return "Thank you for your donation.";
    }
}
