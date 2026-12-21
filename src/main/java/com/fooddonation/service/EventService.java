package com.fooddonation.service;

import com.fooddonation.model.event.CharityEvent;
import com.fooddonation.model.event.EventRegistration;
import com.fooddonation.model.user.Role;
import com.fooddonation.model.user.User;
import com.fooddonation.persistence.EventRepository;
import java.time.Clock;
import java.time.LocalDateTime;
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
        requireCoordinator(caller);
        validate(event);
        event.setCancelled(false);
        return events.save(event);
    }

    public void updateEvent(User caller, CharityEvent event) {
        requireCoordinator(caller);
        validate(event);
        CharityEvent saved = find(event.getId());
        if (saved.isCancelled()) {
            throw new IllegalStateException("A cancelled event can't be edited");
        }
        event.setCancelled(false);
        events.update(event);
    }

    public void cancelEvent(User caller, long eventId) {
        requireCoordinator(caller);
        CharityEvent event = find(eventId);
        if (event.isCancelled()) {
            throw new IllegalStateException("The event is already cancelled");
        }
        event.setCancelled(true);
        events.update(event);
    }

    public List<CharityEvent> getAll() {
        return events.findAll();
    }

    /** Not cancelled, starting after now. */
    public List<CharityEvent> getUpcoming() {
        LocalDateTime now = LocalDateTime.now(clock);
        return events.findAll().stream()
                .filter(event -> !event.isCancelled())
                .filter(event -> event.getStartsAt().isAfter(now))
                .toList();
    }

    /** EVT-4: refuses a full event; creates a ticket number. */
    public EventRegistration register(User caller, long eventId) {
        requireLogin(caller);
        CharityEvent event = find(eventId);
        if (event.isCancelled()) {
            throw new IllegalStateException("The event is cancelled");
        }
        if (!event.getStartsAt().isAfter(LocalDateTime.now(clock))) {
            throw new IllegalStateException("The event has already started");
        }
        List<EventRegistration> registered = events.findRegistrations(eventId);
        if (registered.stream().anyMatch(r -> r.getUser().getId() == caller.getId())) {
            throw new IllegalStateException("You are already registered for this event");
        }
        if (event.getCapacity() > 0 && registered.size() >= event.getCapacity()) {
            throw new IllegalStateException("The event is full");
        }
        EventRegistration registration = new EventRegistration();
        registration.setEvent(event);
        registration.setUser(caller);
        registration.setRegisteredAt(LocalDateTime.now(clock));
        return events.saveRegistration(registration);
    }

    public List<EventRegistration> getRegistrations(User caller, long eventId) {
        requireCoordinator(caller);
        find(eventId);
        return events.findRegistrations(eventId);
    }

    public List<EventRegistration> getMyRegistrations(User caller) {
        requireLogin(caller);
        return events.findRegistrationsByUser(caller.getId());
    }

    public void markAttendance(User caller, long registrationId, boolean attended) {
        requireCoordinator(caller);
        events.updateAttendance(registrationId, attended);
    }

    private CharityEvent find(long eventId) {
        return events.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("No event with id " + eventId));
    }

    private static void validate(CharityEvent event) {
        if (event == null) {
            throw new IllegalArgumentException("Event is required");
        }
        if (event.getTitle() == null || event.getTitle().isBlank()) {
            throw new IllegalArgumentException("Title is required");
        }
        if (event.getType() == null) {
            throw new IllegalArgumentException("Event type is required");
        }
        if (event.getStartsAt() == null) {
            throw new IllegalArgumentException("Start time is required");
        }
        if (event.getCapacity() < 0) {
            throw new IllegalArgumentException("Capacity can't be negative (0 means unlimited)");
        }
    }

    private static void requireLogin(User caller) {
        if (caller == null) {
            throw new SecurityException("Login required");
        }
    }

    private static void requireCoordinator(User caller) {
        requireLogin(caller);
        if (caller.getRole() != Role.COORDINATOR) {
            throw new SecurityException("Only a coordinator can manage events");
        }
    }
}
