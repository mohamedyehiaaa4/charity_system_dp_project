package com.fooddonation.command;

import com.fooddonation.model.user.User;
import com.fooddonation.service.DonationOperations;

/** Rejects a submitted donation with a reason. (owner: Ezz) */
public class RejectDonationCommand implements Command {
    private final DonationOperations donations;
    private final User caller;
    private final long donationId;
    private final String reason;

    public RejectDonationCommand(DonationOperations donations, User caller, long donationId, String reason) {
        this.donations = donations;
        this.caller = caller;
        this.donationId = donationId;
        this.reason = reason;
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
