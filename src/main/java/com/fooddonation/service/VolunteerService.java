package com.fooddonation.service;

import com.fooddonation.model.donation.Donation;
import com.fooddonation.model.user.Role;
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
        requireRole(caller, Role.COORDINATOR);
        return volunteers.findAllVolunteers();
    }

    public List<Volunteer> findBySkill(User caller, Skill skill) {
        return getAll(caller).stream().filter(v -> v.getSkills().contains(skill)).toList();
    }

    public Volunteer getMyProfile(User caller) {
        requireRole(caller, Role.VOLUNTEER);
        return volunteers.findVolunteer(caller.getId()).filter(User::isActive)
                .orElseThrow(() -> new SecurityException("Active volunteer account required"));
    }

    public void updateProfile(User caller, Volunteer volunteer) {
        Volunteer profile = getMyProfile(caller);
        if (volunteer == null || profile.getId() != volunteer.getId()) {
            throw new SecurityException("You can only edit your own volunteer profile");
        }
        if (volunteer.getSkills().contains(null)) {
            throw new IllegalArgumentException("Invalid skill");
        }
        profile.setSkills(volunteer.getSkills());
        profile.setAvailability(volunteer.getAvailability());
        volunteers.saveProfile(profile);
    }

    private static void requireRole(User caller, Role role) {
        if (caller == null || !caller.isActive() || caller.getRole() != role) {
            throw new SecurityException("An active " + role + " account is required");
        }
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
