package com.fooddonation.document;

import com.fooddonation.model.receipt.AnnualDonationSummary;
import com.fooddonation.model.receipt.DonationReceipt;

/** DON-10: a donor's yearly summary for tax purposes. (owner: Resha) */
public class AnnualTaxSummaryDocument extends DocumentGenerator {
    private final AnnualDonationSummary summary;

    public AnnualTaxSummaryDocument(AnnualDonationSummary summary) {
        this.summary = summary;
    }

    @Override
    protected String title() {
        return "Annual donation summary " + summary.getYear() + " (for tax purposes)";
    }

    @Override
    protected String body() {
        StringBuilder text = new StringBuilder()
                .append("Donor: ").append(person(summary.getDonor())).append('\n')
                .append("Issued: ").append(summary.getIssuedAt().format(DATE_TIME)).append('\n')
                .append("Accepted donations: ").append(summary.getReceipts().size()).append('\n')
                .append("Total money donated: ").append(summary.getTotalMoney().toPlainString()).append('\n')
                .append("Food donations (in kind, no money value): ").append(summary.getFoodDonationCount());
        for (DonationReceipt receipt : summary.getReceipts()) {
            text.append("\n  ").append(receipt.getReceiptNumber())
                    .append("  ").append(receipt.getDonatedAt().format(DATE))
                    .append("  ").append(receipt.getDescription())
                    .append("  ").append(receipt.getAmount() != null
                            ? receipt.getAmount().toPlainString() : receipt.getItem());
        }
        return text.toString();
    }

    @Override
    protected String footer() {
        return "Rejected donations and donations still waiting for review are not included.";
    }
}
