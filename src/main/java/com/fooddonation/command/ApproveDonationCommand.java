package com.fooddonation.command;

import com.fooddonation.model.user.User;
import com.fooddonation.service.DonationOperations;

/** Approves a submitted donation. (owner: Ezz) */
public class ApproveDonationCommand implements Command {
    private final DonationOperations donations;
    private final User caller;
    private final long donationId;

    public ApproveDonationCommand(DonationOperations donations, User caller, long donationId) {
        this.donations = donations;
        this.caller = caller;
        this.donationId = donationId;
    }

    @Override
    public void execute() {
        throw new UnsupportedOperationException("TODO Phase 2 (Ezz)");
    }

    @Override
    public String description() {
        throw new UnsupportedOperationException("TODO Phase 2 (Ezz)");
    }
}
