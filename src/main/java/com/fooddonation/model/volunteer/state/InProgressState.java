package com.fooddonation.model.volunteer.state;

import com.fooddonation.model.volunteer.AssignmentStatus;

/** In progress: the volunteer can complete the task. (owner: Ashry) */
public class InProgressState implements AssignmentState {

    @Override
    public AssignmentStatus status() {
        return AssignmentStatus.IN_PROGRESS;
    }

    @Override
    public AssignmentState complete() {
        return new CompleteState();
    }
}
