package com.fooddonation.model.volunteer.state;

import com.fooddonation.model.volunteer.AssignmentStatus;

/** Finds the state object for a stored assignment status (owner: Ashry). */
public final class AssignmentStates {

    private AssignmentStates() {
    }

    public static AssignmentState forStatus(AssignmentStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("An assignment status is required");
        }
        return switch (status) {
            case ASSIGNED -> new AssignedState();
            case IN_PROGRESS -> new InProgressState();
            case COMPLETE -> new CompleteState();
        };
    }
}
