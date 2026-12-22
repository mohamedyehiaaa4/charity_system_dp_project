package com.fooddonation.model.receipt;

import com.fooddonation.model.donation.DonationType;
import com.fooddonation.model.user.Donor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Receipt for one accepted donation (DON-10). It is built from the saved donation whenever it is
 * asked for, so it is never stored. Getters only (it is immutable).
 */
public class DonationReceipt {
    private final String receiptNumber;
    private final long donationId;
    private final Donor donor;
    private final DonationType type;
    private final String description;
    private final String status;
    private final String item;
    private final BigDecimal amount;
    private final LocalDateTime donatedAt;
    private final LocalDateTime issuedAt;

    /**
     * @param item   what was given, e.g. "5 kg of Rice and chicken"; null for money
     * @param amount the money given; null for food
     */
    public DonationReceipt(String receiptNumber, long donationId, Donor donor, DonationType type,
                           String description, String status, String item, BigDecimal amount,
                           LocalDateTime donatedAt, LocalDateTime issuedAt) {
        this.receiptNumber = receiptNumber;
        this.donationId = donationId;
        this.donor = donor;
        this.type = type;
        this.description = description;
        this.status = status;
        this.item = item;
        this.amount = amount;
        this.donatedAt = donatedAt;
        this.issuedAt = issuedAt;
    }

    public String getReceiptNumber() {
        return receiptNumber;
    }

    public long getDonationId() {
        return donationId;
    }

    public Donor getDonor() {
        return donor;
    }

    public DonationType getType() {
        return type;
    }

    public String getDescription() {
        return description;
    }

    public String getStatus() {
        return status;
    }

    public String getItem() {
        return item;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDateTime getDonatedAt() {
        return donatedAt;
    }

    public LocalDateTime getIssuedAt() {
        return issuedAt;
    }
}
