package com.fooddonation.model.volunteer.state;

import com.fooddonation.model.volunteer.AssignmentStatus;

/**
 * State pattern for a volunteer assignment (owner: Ashry): Assigned -> In progress -> Complete.
 * Every move is refused by default, so each state only overrides the move it allows.
 */
public interface AssignmentState {

    AssignmentStatus status();

    default AssignmentState start() {
        throw refuse("start");
    }

    default AssignmentState complete() {
        throw refuse("complete");
    }

    private IllegalStateException refuse(String action) {
        return new IllegalStateException("Can't " + action + " an assignment that is "
                + status().name().toLowerCase().replace('_', ' '));
    }
}
