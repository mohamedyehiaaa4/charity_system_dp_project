package com.fooddonation.model.donation.state;

import com.fooddonation.model.lookup.DonationStatus;

import java.util.Set;

/** Submitted: can be approved or rejected. (owner: Ashry) */
public class SubmittedState implements DonationState {

    @Override
    public String statusName() {
        return DonationStatus.SUBMITTED;
    }

    @Override
    public Set<DonationAction> allowedActions() {
        return Set.of(DonationAction.APPROVE, DonationAction.REJECT);
    }

    @Override
    public DonationState approve() {
        return new ApprovedState();
    }

    @Override
    public DonationState reject() {
        return new RejectedState();
    }
}
