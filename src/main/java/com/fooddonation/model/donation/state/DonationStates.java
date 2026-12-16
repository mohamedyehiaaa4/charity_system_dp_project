package com.fooddonation.model.donation.state;

import com.fooddonation.model.lookup.DonationStatus;

/** Finds the state object for a stored status name (owner: Ashry). */
public final class DonationStates {

    private DonationStates() {
    }

    public static DonationState forStatus(String statusName) {
        if (statusName == null) {
            throw new IllegalArgumentException("A donation status is required");
        }
        return switch (statusName) {
            case DonationStatus.SUBMITTED -> new SubmittedState();
            case DonationStatus.APPROVED -> new ApprovedState();
            case DonationStatus.PICKED_UP -> new PickedUpState();
            case DonationStatus.REJECTED -> new RejectedState();
            case DonationStatus.DELIVERED -> new DeliveredState();
            default -> throw new IllegalArgumentException("Unknown donation status " + statusName);
        };
    }
}
