package com.fooddonation.model.volunteer.state;

import com.fooddonation.model.volunteer.AssignmentStatus;

/** State pattern for a volunteer assignment (owner: Ashry): Assigned -> In progress -> Complete. */
public interface AssignmentState {

    AssignmentStatus status();

    AssignmentState start();

    AssignmentState complete();
}
