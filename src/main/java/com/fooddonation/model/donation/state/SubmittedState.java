package com.fooddonation.model.donation.state;

import java.util.Set;

/** Submitted: can be approved or rejected. (owner: Ashry) */
public class SubmittedState implements DonationState {

    @Override
    public String statusName() {
        throw new UnsupportedOperationException("TODO Phase 2 (Ashry)");
    }

    @Override
    public Set<DonationAction> allowedActions() {
        throw new UnsupportedOperationException("TODO Phase 2 (Ashry)");
    }

    @Override
    public DonationState approve() {
        throw new UnsupportedOperationException("TODO Phase 2 (Ashry)");
    }

    @Override
    public DonationState reject() {
        throw new UnsupportedOperationException("TODO Phase 2 (Ashry)");
    }

    @Override
    public DonationState pickUp() {
        throw new UnsupportedOperationException("TODO Phase 2 (Ashry)");
    }

    @Override
    public DonationState deliver() {
        throw new UnsupportedOperationException("TODO Phase 2 (Ashry)");
    }
}
