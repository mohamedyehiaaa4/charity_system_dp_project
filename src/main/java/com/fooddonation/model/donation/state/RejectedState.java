package com.fooddonation.model.donation.state;

import com.fooddonation.model.lookup.DonationStatus;

import java.util.Set;

/** Rejected: final, every action is refused. (owner: Ashry) */
public class RejectedState implements DonationState {

    @Override
    public String statusName() {
        return DonationStatus.REJECTED;
    }

    @Override
    public Set<DonationAction> allowedActions() {
        return Set.of();
    }
}
