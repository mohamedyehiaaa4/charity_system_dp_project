package com.fooddonation.persistence;

import com.fooddonation.app.AppContext;
import com.fooddonation.model.donation.Donation;
import com.fooddonation.model.user.Skill;
import com.fooddonation.model.user.Volunteer;
import com.fooddonation.model.volunteer.Assignment;
import com.fooddonation.model.volunteer.AssignmentStatus;
import com.fooddonation.model.volunteer.TaskType;
import com.fooddonation.model.volunteer.VolunteerHours;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

/** volunteer_profiles, assignments and volunteer_hours tables. (owner: Ezz) */
public class VolunteerRepository {
    private final DatabaseConnection db;
    private final UserRepository users;
    private final DonationRepository donations;

    public VolunteerRepository(DatabaseConnection db, UserRepository users) {
        this(db, users, new DonationRepository(db, AppContext.createDonationFactory()));
    }

    public VolunteerRepository(DatabaseConnection db, UserRepository users, DonationRepository donations) {
        this.db = db;
        this.users = users;
        this.donations = donations;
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

    public Donation findDonationForAssignment(long id) {
        return donations.findById(id).orElseThrow(() -> new IllegalArgumentException("Donation not found: " + id));
    }

    /** A donation gets one pickup and one delivery, ever: a finished task can't be assigned again either. */
    public Assignment saveAssignment(Assignment assignment) {
        // Check and insert in one statement so concurrent requests cannot both claim the same task.
        String sql = """
                INSERT INTO assignments (volunteer_id, donation_id, task, status, assigned_at)
                SELECT ?, ?, ?, ?, ?
                WHERE NOT EXISTS (
                    SELECT 1 FROM assignments WHERE donation_id = ? AND task = ?
                ) RETURNING id
                """;
        synchronized (db) {
            try (PreparedStatement statement = db.getConnection().prepareStatement(sql)) {
                statement.setLong(1, assignment.getVolunteer().getId());
                statement.setLong(2, assignment.getDonation().getId());
                statement.setString(3, assignment.getTask().name());
                statement.setString(4, assignment.getStatus().name());
                statement.setString(5, assignment.getAssignedAt().toString());
                statement.setLong(6, assignment.getDonation().getId());
                statement.setString(7, assignment.getTask().name());
                try (ResultSet row = statement.executeQuery()) {
                    if (!row.next()) {
                        throw new IllegalStateException("This donation already has a volunteer for its "
                                + assignment.getTask().name().toLowerCase(Locale.ROOT));
                    }
                    assignment.setId(row.getLong("id"));
                    return assignment;
                }
            } catch (SQLException e) {
                throw new IllegalStateException("Could not save assignment", e);
            }
        }
    }

    public void updateAssignmentStatus(long assignmentId, AssignmentStatus status) {
        AssignmentStatus expected = switch (status) {
            case IN_PROGRESS -> AssignmentStatus.ASSIGNED;
            case COMPLETE -> AssignmentStatus.IN_PROGRESS;
            case ASSIGNED -> throw new IllegalArgumentException("Cannot reset an assignment");
        };
        String sql = "UPDATE assignments SET status = ? WHERE id = ? AND status = ?";
        synchronized (db) {
            try (PreparedStatement statement = db.getConnection().prepareStatement(sql)) {
                statement.setString(1, status.name());
                statement.setLong(2, assignmentId);
                statement.setString(3, expected.name());
                if (statement.executeUpdate() != 1) {
                    throw new IllegalStateException("Task changed or no longer exists. Refresh your tasks.");
                }
            } catch (SQLException e) {
                throw new IllegalStateException("Could not update task status", e);
            }
        }
    }

    public Optional<Assignment> findAssignment(long id) {
        return readAssignments(" WHERE id = ?", id).stream().findFirst();
    }

    public List<Assignment> findAssignmentsByVolunteer(long volunteerId) {
        return readAssignments(" WHERE volunteer_id = ?", volunteerId);
    }

    /** True once a volunteer has completed the donation's pickup task. */
    public boolean isPickupComplete(long donationId) {
        String sql = "SELECT 1 FROM assignments WHERE donation_id = ? AND task = ? AND status = ?";
        synchronized (db) {
            try (PreparedStatement statement = db.getConnection().prepareStatement(sql)) {
                statement.setLong(1, donationId);
                statement.setString(2, TaskType.PICKUP.name());
                statement.setString(3, AssignmentStatus.COMPLETE.name());
                try (ResultSet row = statement.executeQuery()) {
                    return row.next();
                }
            } catch (SQLException e) {
                throw new IllegalStateException("Could not check the pickup of donation " + donationId, e);
            }
        }
    }

    public List<Assignment> findAllAssignments() {
        return readAssignments("", null);
    }

    private List<Assignment> readAssignments(String filter, Long id) {
        String sql = "SELECT * FROM assignments" + filter + " ORDER BY assigned_at DESC, id DESC";
        synchronized (db) {
            try (PreparedStatement statement = db.getConnection().prepareStatement(sql)) {
                if (id != null) {
                    statement.setLong(1, id);
                }
                List<Assignment> result = new ArrayList<>();
                try (ResultSet row = statement.executeQuery()) {
                    while (row.next()) {
                        Assignment assignment = new Assignment();
                        assignment.setId(row.getLong("id"));
                        assignment.setVolunteer(assignmentVolunteer(row.getLong("volunteer_id")));
                        assignment.setDonation(findDonationForAssignment(row.getLong("donation_id")));
                        assignment.setTask(TaskType.valueOf(row.getString("task")));
                        assignment.setStatus(AssignmentStatus.valueOf(row.getString("status")));
                        assignment.setAssignedAt(LocalDateTime.parse(row.getString("assigned_at")));
                        result.add(assignment);
                    }
                }
                return result;
            } catch (SQLException e) {
                throw new IllegalStateException("Could not read assignments", e);
            }
        }
    }

    // Changing a user's role must not make past assignments unreadable.
    private Volunteer assignmentVolunteer(long id) {
        return findVolunteer(id).orElseGet(() -> {
            Volunteer former = new Volunteer();
            former.setId(id);
            former.setName(users.findById(id).orElseThrow().getName());
            former.setActive(false);
            return former;
        });
    }

    public VolunteerHours saveHours(VolunteerHours hours) {
        String sql = """
                INSERT INTO volunteer_hours (volunteer_id, work_date, hours, description)
                SELECT ?, ?, ?, ? WHERE
                    (SELECT COALESCE(SUM(hours), 0) FROM volunteer_hours
                     WHERE volunteer_id = ? AND work_date = ?) + ? <= 24
                RETURNING id
                """;
        synchronized (db) {
            try (PreparedStatement statement = db.getConnection().prepareStatement(sql)) {
                statement.setLong(1, hours.getVolunteerId());
                statement.setString(2, hours.getWorkDate().toString());
                statement.setDouble(3, hours.getHours());
                statement.setString(4, hours.getDescription());
                statement.setLong(5, hours.getVolunteerId());
                statement.setString(6, hours.getWorkDate().toString());
                statement.setDouble(7, hours.getHours());
                try (ResultSet row = statement.executeQuery()) {
                    if (!row.next()) {
                        throw new IllegalArgumentException("The daily total cannot exceed 24 hours");
                    }
                    hours.setId(row.getLong("id"));
                    return hours;
                }
            } catch (SQLException e) {
                throw new IllegalStateException("Could not log volunteer hours", e);
            }
        }
    }

    public List<VolunteerHours> findHours(long volunteerId) {
        String sql = "SELECT * FROM volunteer_hours WHERE volunteer_id = ? ORDER BY work_date DESC, id DESC";
        synchronized (db) {
            try (PreparedStatement statement = db.getConnection().prepareStatement(sql)) {
                statement.setLong(1, volunteerId);
                List<VolunteerHours> entries = new ArrayList<>();
                try (ResultSet row = statement.executeQuery()) {
                    while (row.next()) {
                        VolunteerHours hours = new VolunteerHours();
                        hours.setId(row.getLong("id"));
                        hours.setVolunteerId(volunteerId);
                        hours.setWorkDate(LocalDate.parse(row.getString("work_date")));
                        hours.setHours(row.getDouble("hours"));
                        hours.setDescription(row.getString("description"));
                        entries.add(hours);
                    }
                }
                return entries;
            } catch (SQLException e) {
                throw new IllegalStateException("Could not read volunteer hours", e);
            }
        }
    }
}
