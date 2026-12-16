package com.fooddonation.model.donation.state;

import com.fooddonation.model.lookup.DonationStatus;

import java.util.Set;

/** Delivered: final, every action is refused. (owner: Ashry) */
public class DeliveredState implements DonationState {

    @Override
    public String statusName() {
        return DonationStatus.DELIVERED;
    }

    @Override
    public Set<DonationAction> allowedActions() {
        return Set.of();
    }
}
