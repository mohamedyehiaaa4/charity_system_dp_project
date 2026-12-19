package com.fooddonation.model.volunteer.state;

import com.fooddonation.model.volunteer.AssignmentStatus;

/** Complete: final, every move is refused. (owner: Ashry) */
public class CompleteState implements AssignmentState {

    @Override
    public AssignmentStatus status() {
        return AssignmentStatus.COMPLETE;
    }
}
