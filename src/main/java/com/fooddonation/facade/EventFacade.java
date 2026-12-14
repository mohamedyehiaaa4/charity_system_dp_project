package com.fooddonation.facade;

import com.fooddonation.model.event.EventRegistration;
import com.fooddonation.model.user.User;
import com.fooddonation.notification.NotificationService;
import com.fooddonation.service.EventService;

/** Facade pattern. Event actions plus the messages that go with them (EVT-3, COM-3). (owner: Mark) */
public class EventFacade {
    private final EventService events;
    private final NotificationService notifications;

    public EventFacade(EventService events, NotificationService notifications) {
        this.events = events;
        this.notifications = notifications;
    }

    /** Registers and sends the ticket. */
    public EventRegistration registerAndSendTicket(User caller, long eventId) {
        throw new UnsupportedOperationException("TODO Phase 2 (Mark)");
    }

    /** Cancels and tells everyone registered. */
    public void cancelAndNotify(User caller, long eventId) {
        throw new UnsupportedOperationException("TODO Phase 2 (Mark)");
    }

    /** EVT-3: returns how many reminders were sent. */
    public int sendReminders(User caller, long eventId) {
        throw new UnsupportedOperationException("TODO Phase 2 (Mark)");
    }
}
