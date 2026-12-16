package com.fooddonation.model.donation.state;

import com.fooddonation.model.lookup.DonationStatus;

import java.util.Set;

/** Approved: can be picked up. (owner: Ashry) */
public class ApprovedState implements DonationState {

    @Override
    public String statusName() {
        return DonationStatus.APPROVED;
    }

    @Override
    public Set<DonationAction> allowedActions() {
        return Set.of(DonationAction.PICK_UP);
    }

    @Override
    public DonationState pickUp() {
        return new PickedUpState();
    }
}
