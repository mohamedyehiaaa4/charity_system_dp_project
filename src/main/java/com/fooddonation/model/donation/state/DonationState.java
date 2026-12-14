package com.fooddonation.model.donation.state;

import java.util.Set;

/**
 * State pattern (owner: Ashry). One object per donation status. Each action returns the next state,
 * or throws IllegalStateException if the action isn't allowed in this status.
 * DonationService keeps the rejection reason and saves the new status; the states only decide the moves.
 */
public interface DonationState {

    /** The status name this state stands for: one of the DonationStatus constants. */
    String statusName();

    /** The actions allowed now. The coordinator screen enables only these buttons. */
    Set<DonationAction> allowedActions();

    DonationState approve();

    DonationState reject();

    DonationState pickUp();

    DonationState deliver();
}
