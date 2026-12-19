package com.fooddonation.command;

import com.fooddonation.model.user.User;
import com.fooddonation.service.DonationOperations;

/** Marks a picked-up donation as delivered. (owner: Ezz) */
public class MarkDeliveredCommand implements Command {
    private final DonationOperations donations;
    private final User caller;
    private final long donationId;

    public MarkDeliveredCommand(DonationOperations donations, User caller, long donationId) {
        this.donations = donations;
        this.caller = caller;
        this.donationId = donationId;
    }

    @Override
    public void execute() {
        donations.markDelivered(caller, donationId);
    }

    @Override
    public String description() {
        return "Delivered donation #" + donationId;
    }
}
