package com.fooddonation.model.volunteer.state;

import com.fooddonation.model.volunteer.AssignmentStatus;

/** Assigned: the volunteer can start the task. (owner: Ashry) */
public class AssignedState implements AssignmentState {

    @Override
    public AssignmentStatus status() {
        return AssignmentStatus.ASSIGNED;
    }

    @Override
    public AssignmentState start() {
        return new InProgressState();
    }
}
