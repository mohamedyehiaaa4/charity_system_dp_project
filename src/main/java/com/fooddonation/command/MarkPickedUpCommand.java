package com.fooddonation.command;

import com.fooddonation.model.user.User;
import com.fooddonation.service.DonationOperations;

/** Marks an approved donation as picked up. (owner: Ezz) */
public class MarkPickedUpCommand implements Command {
    private final DonationOperations donations;
    private final User caller;
    private final long donationId;

    public MarkPickedUpCommand(DonationOperations donations, User caller, long donationId) {
        this.donations = donations;
        this.caller = caller;
        this.donationId = donationId;
    }

    @Override
    public void execute() {
        donations.markPickedUp(caller, donationId);
    }

    @Override
    public String description() {
        return "Picked up donation #" + donationId;
    }
}
