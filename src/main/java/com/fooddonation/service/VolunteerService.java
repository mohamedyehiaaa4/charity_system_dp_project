package com.fooddonation.service;

import com.fooddonation.model.donation.Donation;
import com.fooddonation.model.user.Skill;
import com.fooddonation.model.user.User;
import com.fooddonation.model.user.Volunteer;
import com.fooddonation.model.volunteer.Assignment;
import com.fooddonation.model.volunteer.TaskType;
import com.fooddonation.model.volunteer.VolunteerHours;
import com.fooddonation.notification.NotificationService;
import com.fooddonation.persistence.UserRepository;
import com.fooddonation.persistence.VolunteerRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/** VOL-1..4: volunteer profiles, assignments, hours and certificates. (owner: Ezz) */
public class VolunteerService {
    private final VolunteerRepository volunteers;
    private final UserRepository users;
    private final NotificationService notifications;
    private final Clock clock;

    public VolunteerService(VolunteerRepository volunteers, UserRepository users, NotificationService notifications, Clock clock) {
        this.volunteers = volunteers;
        this.users = users;
        this.notifications = notifications;
        this.clock = clock;
    }

    public List<Volunteer> getAll(User caller) {
        throw new UnsupportedOperationException("TODO Phase 2 (Ezz)");
    }

    public List<Volunteer> findBySkill(User caller, Skill skill) {
        throw new UnsupportedOperationException("TODO Phase 2 (Ezz)");
    }

    public void updateProfile(User caller, Volunteer volunteer) {
        throw new UnsupportedOperationException("TODO Phase 2 (Ezz)");
    }

    /** VOL-4: volunteers whose skills fit the task, best match first. */
    public List<Volunteer> suggestVolunteers(User caller, Donation donation, TaskType task) {
        throw new UnsupportedOperationException("TODO Phase 2 (Ezz)");
    }

    /** VOL-2: also notifies the volunteer through NotificationService (COM-3). */
    public Assignment assign(User caller, long volunteerId, long donationId, TaskType task) {
        throw new UnsupportedOperationException("TODO Phase 2 (Ezz)");
    }

    public void startAssignment(User caller, long assignmentId) {
        throw new UnsupportedOperationException("TODO Phase 2 (Ezz)");
    }

    public void completeAssignment(User caller, long assignmentId) {
        throw new UnsupportedOperationException("TODO Phase 2 (Ezz)");
    }

    /** For the signed-in volunteer. */
    public List<Assignment> getMyAssignments(User caller) {
        throw new UnsupportedOperationException("TODO Phase 2 (Ezz)");
    }

    public List<Assignment> getAllAssignments(User caller) {
        throw new UnsupportedOperationException("TODO Phase 2 (Ezz)");
    }

    public VolunteerHours logHours(User caller, LocalDate workDate, double hours, String description) {
        throw new UnsupportedOperationException("TODO Phase 2 (Ezz)");
    }

    public double totalHours(long volunteerId) {
        throw new UnsupportedOperationException("TODO Phase 2 (Ezz)");
    }

    /** VOL-3: uses VolunteerCertificateDocument. */
    public String certificate(User caller) {
        throw new UnsupportedOperationException("TODO Phase 2 (Ezz)");
    }
}
