package com.fooddonation.model.donation.state;

import com.fooddonation.model.lookup.DonationStatus;

import java.util.Set;

/** Picked up: can be delivered. (owner: Ashry) */
public class PickedUpState implements DonationState {

    @Override
    public String statusName() {
        return DonationStatus.PICKED_UP;
    }

    @Override
    public Set<DonationAction> allowedActions() {
        return Set.of(DonationAction.DELIVER);
    }

    @Override
    public DonationState deliver() {
        return new DeliveredState();
    }
}
