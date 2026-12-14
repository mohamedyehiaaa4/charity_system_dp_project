package com.fooddonation.model.beneficiary;

import com.fooddonation.model.donation.Donation;
import java.time.LocalDate;

/** BEN-3: part of a donation given to a beneficiary. */
public class Distribution {
    private long id;
    private Donation donation;
    private Beneficiary beneficiary;
    private double quantity;
    private LocalDate distributedOn;
    private String notes;

    public Distribution() {
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public Donation getDonation() {
        return donation;
    }

    public void setDonation(Donation donation) {
        this.donation = donation;
    }

    public Beneficiary getBeneficiary() {
        return beneficiary;
    }

    public void setBeneficiary(Beneficiary beneficiary) {
        this.beneficiary = beneficiary;
    }

    public double getQuantity() {
        return quantity;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }

    public LocalDate getDistributedOn() {
        return distributedOn;
    }

    public void setDistributedOn(LocalDate distributedOn) {
        this.distributedOn = distributedOn;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
