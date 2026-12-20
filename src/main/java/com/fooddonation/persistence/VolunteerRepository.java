package com.fooddonation.persistence;

import com.fooddonation.model.user.Skill;
import com.fooddonation.model.user.Volunteer;
import com.fooddonation.model.volunteer.Assignment;
import com.fooddonation.model.volunteer.AssignmentStatus;
import com.fooddonation.model.volunteer.VolunteerHours;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/** volunteer_profiles, assignments and volunteer_hours tables. (owner: Ezz) */
public class VolunteerRepository {
    private final DatabaseConnection db;
    private final UserRepository users;

    public VolunteerRepository(DatabaseConnection db, UserRepository users) {
        this.db = db;
        this.users = users;
    }

    public List<Volunteer> findAllVolunteers() {
        return readVolunteers(null);
    }

    public Optional<Volunteer> findVolunteer(long userId) {
        return readVolunteers(userId).stream().findFirst();
    }

    private List<Volunteer> readVolunteers(Long userId) {
        String sql = """
                SELECT u.*, p.skills, p.availability FROM users u
                LEFT JOIN volunteer_profiles p ON p.user_id = u.id
                WHERE u.role = 'VOLUNTEER'
                """ + (userId == null ? " ORDER BY u.name, u.id" : " AND u.id = ?");
        synchronized (db) {
            try (PreparedStatement statement = db.getConnection().prepareStatement(sql)) {
                if (userId != null) {
                    statement.setLong(1, userId);
                }
                List<Volunteer> result = new ArrayList<>();
                try (ResultSet row = statement.executeQuery()) {
                    while (row.next()) {
                        Volunteer volunteer = (Volunteer) users.toUser(row);
                        String skills = row.getString("skills");
                        if (skills != null && !skills.isBlank()) {
                            for (String skill : skills.split(",")) {
                                volunteer.getSkills().add(Skill.valueOf(skill.trim()));
                            }
                        }
                        String availability = row.getString("availability");
                        volunteer.setAvailability(availability == null ? "" : availability);
                        result.add(volunteer);
                    }
                }
                return result;
            } catch (SQLException e) {
                throw new IllegalStateException("Could not load volunteers", e);
            }
        }
    }

    /** Inserts or updates the volunteer_profiles row. */
    public void saveProfile(Volunteer volunteer) {
        String sql = """
                INSERT INTO volunteer_profiles (user_id, skills, availability)
                SELECT id, ?, ? FROM users WHERE id = ? AND role = 'VOLUNTEER'
                ON CONFLICT(user_id) DO UPDATE SET skills = excluded.skills, availability = excluded.availability
                """;
        synchronized (db) {
            try (PreparedStatement statement = db.getConnection().prepareStatement(sql)) {
                statement.setString(1, volunteer.getSkills().stream().distinct().map(Skill::name)
                        .collect(Collectors.joining(",")));
                statement.setString(2, volunteer.getAvailability() == null ? "" : volunteer.getAvailability().trim());
                statement.setLong(3, volunteer.getId());
                if (statement.executeUpdate() != 1) {
                    throw new IllegalArgumentException("Volunteer not found");
                }
            } catch (SQLException e) {
                throw new IllegalStateException("Could not save volunteer profile", e);
            }
        }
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
