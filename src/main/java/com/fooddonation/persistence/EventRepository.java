package com.fooddonation.persistence;

import com.fooddonation.model.event.CharityEvent;
import com.fooddonation.model.event.EventRegistration;
import java.util.List;
import java.util.Optional;

/** charity_events and event_registrations tables. (owner: Mark) */
public class EventRepository {
    private final DatabaseConnection db;

    public EventRepository(DatabaseConnection db) {
        this.db = db;
    }

    public CharityEvent save(CharityEvent event) {
        throw new UnsupportedOperationException("TODO Phase 2 (Mark)");
    }

    public void update(CharityEvent event) {
        throw new UnsupportedOperationException("TODO Phase 2 (Mark)");
    }

    public Optional<CharityEvent> findById(long id) {
        throw new UnsupportedOperationException("TODO Phase 2 (Mark)");
    }

    public List<CharityEvent> findAll() {
        throw new UnsupportedOperationException("TODO Phase 2 (Mark)");
    }

    public EventRegistration saveRegistration(EventRegistration registration) {
        throw new UnsupportedOperationException("TODO Phase 2 (Mark)");
    }

    public void updateAttendance(long registrationId, boolean attended) {
        throw new UnsupportedOperationException("TODO Phase 2 (Mark)");
    }

    public List<EventRegistration> findRegistrations(long eventId) {
        throw new UnsupportedOperationException("TODO Phase 2 (Mark)");
    }

    public List<EventRegistration> findRegistrationsByUser(long userId) {
        throw new UnsupportedOperationException("TODO Phase 2 (Mark)");
    }
}
