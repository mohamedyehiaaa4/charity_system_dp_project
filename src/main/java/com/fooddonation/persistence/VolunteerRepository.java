package com.fooddonation.persistence;

import com.fooddonation.model.user.Volunteer;
import com.fooddonation.model.volunteer.Assignment;
import com.fooddonation.model.volunteer.AssignmentStatus;
import com.fooddonation.model.volunteer.VolunteerHours;
import java.util.List;
import java.util.Optional;

/** volunteer_profiles, assignments and volunteer_hours tables. (owner: Ezz) */
public class VolunteerRepository {
    private final DatabaseConnection db;
    private final UserRepository users;

    public VolunteerRepository(DatabaseConnection db, UserRepository users) {
        this.db = db;
        this.users = users;
    }

    public List<Volunteer> findAllVolunteers() {
        throw new UnsupportedOperationException("TODO Phase 2 (Ezz)");
    }

    public Optional<Volunteer> findVolunteer(long userId) {
        throw new UnsupportedOperationException("TODO Phase 2 (Ezz)");
    }

    /** Inserts or updates the volunteer_profiles row. */
    public void saveProfile(Volunteer volunteer) {
        throw new UnsupportedOperationException("TODO Phase 2 (Ezz)");
    }

    public Assignment saveAssignment(Assignment assignment) {
        throw new UnsupportedOperationException("TODO Phase 2 (Ezz)");
    }

    public void updateAssignmentStatus(long assignmentId, AssignmentStatus status) {
        throw new UnsupportedOperationException("TODO Phase 2 (Ezz)");
    }

    public Optional<Assignment> findAssignment(long id) {
        throw new UnsupportedOperationException("TODO Phase 2 (Ezz)");
    }

    public List<Assignment> findAssignmentsByVolunteer(long volunteerId) {
        throw new UnsupportedOperationException("TODO Phase 2 (Ezz)");
    }

    public List<Assignment> findAllAssignments() {
        throw new UnsupportedOperationException("TODO Phase 2 (Ezz)");
    }

    public VolunteerHours saveHours(VolunteerHours hours) {
        throw new UnsupportedOperationException("TODO Phase 2 (Ezz)");
    }

    public List<VolunteerHours> findHours(long volunteerId) {
        throw new UnsupportedOperationException("TODO Phase 2 (Ezz)");
    }
}
