package com.fooddonation.service;

import com.fooddonation.model.event.CharityEvent;
import com.fooddonation.model.event.EventRegistration;
import com.fooddonation.model.user.User;
import com.fooddonation.persistence.EventRepository;
import java.time.Clock;
import java.util.List;

/** EVT-1..2: events, registrations, tickets and attendance. Messages go through EventFacade. (owner: Mark) */
public class EventService {
    private final EventRepository events;
    private final Clock clock;

    public EventService(EventRepository events, Clock clock) {
        this.events = events;
        this.clock = clock;
    }

    public CharityEvent createEvent(User caller, CharityEvent event) {
        throw new UnsupportedOperationException("TODO Phase 2 (Mark)");
    }

    public void updateEvent(User caller, CharityEvent event) {
        throw new UnsupportedOperationException("TODO Phase 2 (Mark)");
    }

    public void cancelEvent(User caller, long eventId) {
        throw new UnsupportedOperationException("TODO Phase 2 (Mark)");
    }

    public List<CharityEvent> getAll() {
        throw new UnsupportedOperationException("TODO Phase 2 (Mark)");
    }

    /** Not cancelled, starting after now. */
    public List<CharityEvent> getUpcoming() {
        throw new UnsupportedOperationException("TODO Phase 2 (Mark)");
    }

    /** EVT-4: refuses a full event; creates a ticket number. */
    public EventRegistration register(User caller, long eventId) {
        throw new UnsupportedOperationException("TODO Phase 2 (Mark)");
    }

    public List<EventRegistration> getRegistrations(User caller, long eventId) {
        throw new UnsupportedOperationException("TODO Phase 2 (Mark)");
    }

    public List<EventRegistration> getMyRegistrations(User caller) {
        throw new UnsupportedOperationException("TODO Phase 2 (Mark)");
    }

    public void markAttendance(User caller, long registrationId, boolean attended) {
        throw new UnsupportedOperationException("TODO Phase 2 (Mark)");
    }
}
