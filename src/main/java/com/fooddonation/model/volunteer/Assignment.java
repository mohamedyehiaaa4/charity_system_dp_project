package com.fooddonation.model.volunteer;

import com.fooddonation.model.donation.Donation;
import com.fooddonation.model.user.Volunteer;
import java.time.LocalDateTime;

/** VOL-2: a volunteer assigned to pick up or deliver one donation. */
public class Assignment {
    private long id;
    private Volunteer volunteer;
    private Donation donation;
    private TaskType task;
    private AssignmentStatus status;
    private LocalDateTime assignedAt;

    public Assignment() {
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public Volunteer getVolunteer() {
        return volunteer;
    }

    public void setVolunteer(Volunteer volunteer) {
        this.volunteer = volunteer;
    }

    public Donation getDonation() {
        return donation;
    }

    public void setDonation(Donation donation) {
        this.donation = donation;
    }

    public TaskType getTask() {
        return task;
    }

    public void setTask(TaskType task) {
        this.task = task;
    }

    public AssignmentStatus getStatus() {
        return status;
    }

    public void setStatus(AssignmentStatus status) {
        this.status = status;
    }

    public LocalDateTime getAssignedAt() {
        return assignedAt;
    }

    public void setAssignedAt(LocalDateTime assignedAt) {
        this.assignedAt = assignedAt;
    }
}
