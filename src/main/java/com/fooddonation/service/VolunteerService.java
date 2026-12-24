package com.fooddonation.service;

import com.fooddonation.document.VolunteerCertificateDocument;
import com.fooddonation.model.donation.Donation;
import com.fooddonation.model.donation.FoodDonation;
import com.fooddonation.model.lookup.DonationStatus;
import com.fooddonation.model.user.Role;
import com.fooddonation.model.user.Skill;
import com.fooddonation.model.user.User;
import com.fooddonation.model.user.Volunteer;
import com.fooddonation.model.volunteer.Assignment;
import com.fooddonation.model.volunteer.AssignmentStatus;
import com.fooddonation.model.volunteer.TaskType;
import com.fooddonation.model.volunteer.VolunteerHours;
import com.fooddonation.model.volunteer.state.AssignmentState;
import com.fooddonation.model.volunteer.state.AssignmentStates;
import com.fooddonation.notification.NotificationService;
import com.fooddonation.persistence.UserRepository;
import com.fooddonation.persistence.VolunteerRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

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
        requireRole(caller, Role.COORDINATOR);
        FoodDonation food = requireFoodTask(donation, task);
        return volunteers.findAllVolunteers().stream()
                .filter(v -> eligible(v, task))
                .sorted(Comparator.comparingInt((Volunteer v) -> availabilityRank(v, food, task))
                        .thenComparing(v -> !v.getSkills().contains(Skill.DRIVER)))
                .toList();
    }

    private static FoodDonation requireFoodTask(Donation donation, TaskType task) {
        if (task == null || donation == null || !(donation.getBaseDonation() instanceof FoodDonation food)) {
            throw new IllegalArgumentException("Select a food donation and task");
        }
        return food;
    }

    private static boolean eligible(Volunteer volunteer, TaskType task) {
        return volunteer.isActive() && (volunteer.getSkills().contains(Skill.DRIVER)
                || (task == TaskType.PICKUP && volunteer.getSkills().contains(Skill.PACKER)));
    }

    // Availability is free text. A weekday is a ranking hint, never proof of a time slot.
    private static int availabilityRank(Volunteer volunteer, FoodDonation food, TaskType task) {
        String availability = volunteer.getAvailability();
        if (availability.isBlank()) {
            return 2;
        }
        if (task == TaskType.PICKUP && food.getPickupStart() != null) {
            String day = food.getPickupStart().getDayOfWeek().name();
            String text = availability.toUpperCase(Locale.ROOT);
            if (text.matches(day + "S?(\\s+.*)?")) {
                return 0;
            }
        }
        return 1;
    }

    /** VOL-2: also notifies the volunteer through NotificationService (COM-3). */
    public Assignment assign(User caller, long volunteerId, long donationId, TaskType task) {
        requireRole(caller, Role.COORDINATOR);
        Donation donation = volunteers.findDonationForAssignment(donationId);
        requireFoodTask(donation, task);
        String status = donation.getStatus().getName();
        if (!DonationStatus.APPROVED.equals(status)
                && !(task == TaskType.DELIVERY && DonationStatus.PICKED_UP.equals(status))) {
            throw new IllegalStateException("Cannot assign this task while the donation is " + status);
        }
        if (task == TaskType.DELIVERY) {
            requirePickedUp(donation);
        }
        Volunteer volunteer = volunteers.findVolunteer(volunteerId)
                .orElseThrow(() -> new IllegalArgumentException("Volunteer not found"));
        if (!eligible(volunteer, task)) {
            throw new IllegalArgumentException("Select an active volunteer with the required skills");
        }

        Assignment assignment = new Assignment();
        assignment.setVolunteer(volunteer);
        assignment.setDonation(donation);
        assignment.setTask(task);
        assignment.setStatus(AssignmentStatus.ASSIGNED);
        assignment.setAssignedAt(LocalDateTime.now(clock));
        Assignment saved = volunteers.saveAssignment(assignment);

        String label = task == TaskType.PICKUP ? "Pickup" : "Delivery";
        try {
            notifications.notifyByPreference(volunteer.toRecipient(),
                    "New task: " + label + " for donation #" + donationId,
                    "You have been assigned " + label.toLowerCase(Locale.ROOT) + " for donation #" + donationId
                            + ". Open My tasks for details.");
        } catch (RuntimeException e) {
            // The assignment is already saved. Retrying it would create a second task.
            System.err.println("Could not notify volunteer for assignment #" + saved.getId() + ": " + e.getMessage());
        }
        return saved;
    }

    public void startAssignment(User caller, long assignmentId) {
        AssignmentState next = ownState(caller, assignmentId).start();
        Assignment assignment = volunteers.findAssignment(assignmentId).orElseThrow();
        if (assignment.getTask() == TaskType.DELIVERY) {
            requirePickedUp(assignment.getDonation());
        }
        volunteers.updateAssignmentStatus(assignmentId, next.status());
    }

    public void completeAssignment(User caller, long assignmentId) {
        AssignmentState next = ownState(caller, assignmentId).complete();
        volunteers.updateAssignmentStatus(assignmentId, next.status());
    }

    /** Food is delivered only after a volunteer has completed its pickup. */
    private void requirePickedUp(Donation donation) {
        if (!DonationStatus.PICKED_UP.equals(donation.getStatus().getName())
                && !volunteers.isPickupComplete(donation.getId())) {
            throw new IllegalStateException("A volunteer has to complete the pickup before the delivery");
        }
    }

    private AssignmentState ownState(User caller, long assignmentId) {
        requireRole(caller, Role.VOLUNTEER);
        Assignment assignment = volunteers.findAssignment(assignmentId)
                .orElseThrow(() -> new IllegalArgumentException("Assignment not found"));
        Volunteer owner = assignment.getVolunteer();
        if (owner.getId() != caller.getId() || !owner.isActive()) {
            throw new SecurityException("Only the assigned volunteer can update this task");
        }
        return AssignmentStates.forStatus(assignment.getStatus());
    }

    /** For the signed-in volunteer. */
    public List<Assignment> getMyAssignments(User caller) {
        requireRole(caller, Role.VOLUNTEER);
        return volunteers.findAssignmentsByVolunteer(caller.getId());
    }

    public List<Assignment> getAllAssignments(User caller) {
        requireRole(caller, Role.COORDINATOR);
        return volunteers.findAllAssignments();
    }

    public VolunteerHours logHours(User caller, LocalDate workDate, double hours, String description) {
        Volunteer volunteer = getMyProfile(caller);
        if (workDate == null || workDate.isAfter(LocalDate.now(clock))) {
            throw new IllegalArgumentException("Select today or an earlier work date");
        }
        if (!Double.isFinite(hours) || hours <= 0 || hours > 24) {
            throw new IllegalArgumentException("Hours must be greater than zero and no more than 24");
        }
        VolunteerHours entry = new VolunteerHours();
        entry.setVolunteerId(volunteer.getId());
        entry.setWorkDate(workDate);
        entry.setHours(hours);
        entry.setDescription(description == null ? "" : description.trim());
        return volunteers.saveHours(entry);
    }

    public List<VolunteerHours> getMyHours(User caller) {
        return volunteers.findHours(getMyProfile(caller).getId());
    }

    public double totalHours(long volunteerId) {
        return volunteers.findHours(volunteerId).stream()
                .map(entry -> BigDecimal.valueOf(entry.getHours()))
                .reduce(BigDecimal.ZERO, BigDecimal::add).doubleValue();
    }

    /** VOL-3: uses VolunteerCertificateDocument. */
    public String certificate(User caller) {
        Volunteer volunteer = getMyProfile(caller);
        double hours = totalHours(volunteer.getId());
        if (hours <= 0) {
            throw new IllegalStateException("Log volunteer hours before generating a certificate");
        }
        LocalDate issuedOn = LocalDate.now(clock);
        String reference = String.format(Locale.ROOT, "CERT-%d-%06d", issuedOn.getYear(), volunteer.getId());
        return new VolunteerCertificateDocument(volunteer, hours, issuedOn).generate()
                + "\n\nCertificate number: " + reference;
    }
}
