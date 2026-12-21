package com.fooddonation.persistence;

import com.fooddonation.model.event.CharityEvent;
import com.fooddonation.model.event.CharityEventType;
import com.fooddonation.model.event.EventRegistration;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** charity_events and event_registrations tables. (owner: Mark) */
public class EventRepository {
    private final DatabaseConnection db;
    private final UserRepository users;

    public EventRepository(DatabaseConnection db, UserRepository users) {
        this.db = db;
        this.users = users;
    }

    /** Adds a new event and gives it the id the database made for it. */
    public CharityEvent save(CharityEvent event) {
        String sql = "INSERT INTO charity_events (title, type, starts_at, location, capacity, description, cancelled) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        synchronized (db) {
            try (PreparedStatement statement = db.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                fill(statement, event);
                statement.executeUpdate();
                try (ResultSet keys = statement.getGeneratedKeys()) {
                    keys.next();
                    event.setId(keys.getLong(1));
                }
                return event;
            } catch (SQLException e) {
                throw new IllegalStateException("Could not save event " + event.getTitle(), e);
            }
        }
    }

    public void update(CharityEvent event) {
        String sql = "UPDATE charity_events SET title = ?, type = ?, starts_at = ?, location = ?, capacity = ?, "
                + "description = ?, cancelled = ? WHERE id = ?";
        synchronized (db) {
            try (PreparedStatement statement = db.getConnection().prepareStatement(sql)) {
                fill(statement, event);
                statement.setLong(8, event.getId());
                statement.executeUpdate();
            } catch (SQLException e) {
                throw new IllegalStateException("Could not update event " + event.getId(), e);
            }
        }
    }

    public Optional<CharityEvent> findById(long id) {
        synchronized (db) {
            try (PreparedStatement statement = db.getConnection()
                    .prepareStatement("SELECT * FROM charity_events WHERE id = ?")) {
                statement.setLong(1, id);
                try (ResultSet row = statement.executeQuery()) {
                    return row.next() ? Optional.of(toEvent(row)) : Optional.empty();
                }
            } catch (SQLException e) {
                throw new IllegalStateException("Could not load event " + id, e);
            }
        }
    }

    /** Every event, soonest first. */
    public List<CharityEvent> findAll() {
        synchronized (db) {
            try (PreparedStatement statement = db.getConnection()
                    .prepareStatement("SELECT * FROM charity_events ORDER BY starts_at, id");
                 ResultSet row = statement.executeQuery()) {
                List<CharityEvent> events = new ArrayList<>();
                while (row.next()) {
                    events.add(toEvent(row));
                }
                return events;
            } catch (SQLException e) {
                throw new IllegalStateException("Could not load events", e);
            }
        }
    }

    /**
     * Adds the registration and gives it its ticket number, TKT-eventId-000034. The number needs the
     * new row's id, so the row is inserted with a temporary unique value and updated in the same transaction.
     */
    public EventRegistration saveRegistration(EventRegistration registration) {
        String insert = "INSERT INTO event_registrations (event_id, user_id, ticket_number, registered_at, attended) "
                + "VALUES (?, ?, ?, ?, ?)";
        synchronized (db) {
            Connection connection = db.getConnection();
            try {
                connection.setAutoCommit(false);
                long id;
                try (PreparedStatement statement = connection.prepareStatement(insert, Statement.RETURN_GENERATED_KEYS)) {
                    statement.setLong(1, registration.getEvent().getId());
                    statement.setLong(2, registration.getUser().getId());
                    statement.setString(3, "PENDING-" + UUID.randomUUID());
                    statement.setString(4, registration.getRegisteredAt().toString());
                    statement.setInt(5, registration.isAttended() ? 1 : 0);
                    statement.executeUpdate();
                    try (ResultSet keys = statement.getGeneratedKeys()) {
                        keys.next();
                        id = keys.getLong(1);
                    }
                }
                String ticket = String.format("TKT-%d-%06d", registration.getEvent().getId(), id);
                try (PreparedStatement statement = connection
                        .prepareStatement("UPDATE event_registrations SET ticket_number = ? WHERE id = ?")) {
                    statement.setString(1, ticket);
                    statement.setLong(2, id);
                    statement.executeUpdate();
                }
                connection.commit();
                registration.setId(id);
                registration.setTicketNumber(ticket);
                return registration;
            } catch (SQLException e) {
                rollback(connection);
                throw new IllegalStateException("Could not save the registration for event "
                        + registration.getEvent().getId(), e);
            } finally {
                autoCommit(connection);
            }
        }
    }

    public void updateAttendance(long registrationId, boolean attended) {
        synchronized (db) {
            try (PreparedStatement statement = db.getConnection()
                    .prepareStatement("UPDATE event_registrations SET attended = ? WHERE id = ?")) {
                statement.setInt(1, attended ? 1 : 0);
                statement.setLong(2, registrationId);
                statement.executeUpdate();
            } catch (SQLException e) {
                throw new IllegalStateException("Could not update attendance for registration " + registrationId, e);
            }
        }
    }

    /** Everyone registered for the event, in the order they registered. */
    public List<EventRegistration> findRegistrations(long eventId) {
        return findRegistrations("SELECT * FROM event_registrations WHERE event_id = ? ORDER BY id", eventId);
    }

    /** The user's tickets, newest first. */
    public List<EventRegistration> findRegistrationsByUser(long userId) {
        return findRegistrations("SELECT * FROM event_registrations WHERE user_id = ? ORDER BY id DESC", userId);
    }

    private List<EventRegistration> findRegistrations(String sql, long id) {
        synchronized (db) {
            try (PreparedStatement statement = db.getConnection().prepareStatement(sql)) {
                statement.setLong(1, id);
                List<EventRegistration> registrations = new ArrayList<>();
                try (ResultSet row = statement.executeQuery()) {
                    while (row.next()) {
                        registrations.add(toRegistration(row));
                    }
                }
                return registrations;
            } catch (SQLException e) {
                throw new IllegalStateException("Could not load registrations", e);
            }
        }
    }

    // the event's fields in the order of the INSERT and UPDATE columns
    private static void fill(PreparedStatement statement, CharityEvent event) throws SQLException {
        statement.setString(1, event.getTitle());
        statement.setString(2, event.getType().name());            // FOOD_DRIVE -> "FOOD_DRIVE"
        statement.setString(3, event.getStartsAt().toString());    // ISO text, e.g. 2026-12-24T18:00
        statement.setString(4, event.getLocation());
        statement.setInt(5, event.getCapacity());
        statement.setString(6, event.getDescription());
        statement.setInt(7, event.isCancelled() ? 1 : 0);          // true -> 1
    }

    // one charity_events row -> one CharityEvent (the reverse of fill)
    private static CharityEvent toEvent(ResultSet row) throws SQLException {
        CharityEvent event = new CharityEvent();
        event.setId(row.getLong("id"));
        event.setTitle(row.getString("title"));
        event.setType(CharityEventType.valueOf(row.getString("type")));
        event.setStartsAt(LocalDateTime.parse(row.getString("starts_at")));
        event.setLocation(row.getString("location"));
        event.setCapacity(row.getInt("capacity"));
        event.setDescription(row.getString("description"));
        event.setCancelled(row.getInt("cancelled") == 1);
        return event;
    }

    // one event_registrations row -> one EventRegistration, with its event and user loaded
    private EventRegistration toRegistration(ResultSet row) throws SQLException {
        long eventId = row.getLong("event_id");
        long userId = row.getLong("user_id");
        EventRegistration registration = new EventRegistration();
        registration.setId(row.getLong("id"));
        registration.setEvent(findById(eventId)
                .orElseThrow(() -> new IllegalStateException("No event with id " + eventId)));
        registration.setUser(users.findById(userId)
                .orElseThrow(() -> new IllegalStateException("No user with id " + userId)));
        registration.setTicketNumber(row.getString("ticket_number"));
        registration.setRegisteredAt(LocalDateTime.parse(row.getString("registered_at")));
        registration.setAttended(row.getInt("attended") == 1);
        return registration;
    }

    private static void rollback(Connection connection) {
        try {
            connection.rollback();
        } catch (SQLException ignored) {
            // the original error is the one worth reporting
        }
    }

    private static void autoCommit(Connection connection) {
        try {
            connection.setAutoCommit(true);
        } catch (SQLException e) {
            throw new IllegalStateException("Could not restore auto-commit", e);
        }
    }
}
