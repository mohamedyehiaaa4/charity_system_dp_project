package com.fooddonation.facade;

import com.fooddonation.model.event.CharityEvent;
import com.fooddonation.model.event.EventRegistration;
import com.fooddonation.model.user.User;
import com.fooddonation.notification.NotificationService;
import com.fooddonation.service.EventService;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Facade pattern. Event actions plus the messages that go with them (EVT-3, COM-3).
 * EventService holds the rules; this class only calls it and sends the messages. (owner: Mark)
 */
public class EventFacade {
    private static final DateTimeFormatter WHEN = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final EventService events;
    private final NotificationService notifications;

    public EventFacade(EventService events, NotificationService notifications) {
        this.events = events;
        this.notifications = notifications;
    }

    /** Registers and sends the ticket. */
    public EventRegistration registerAndSendTicket(User caller, long eventId) {
        EventRegistration registration = events.register(caller, eventId);
        CharityEvent event = registration.getEvent();
        notifications.notifyByPreference(caller.toRecipient(),
                "Your ticket: " + registration.getTicketNumber(),
                "You are registered for " + event.getTitle() + ".\n" + details(event)
                        + "\nTicket: " + registration.getTicketNumber());
        return registration;
    }

    /** Cancels and tells everyone registered. */
    public void cancelAndNotify(User caller, long eventId) {
        List<EventRegistration> registered = events.getRegistrations(caller, eventId);
        events.cancelEvent(caller, eventId);
        for (EventRegistration registration : registered) {
            CharityEvent event = registration.getEvent();
            notifications.notifyByPreference(registration.getUser().toRecipient(),
                    "Event cancelled: " + event.getTitle(),
                    event.getTitle() + " on " + event.getStartsAt().format(WHEN) + " has been cancelled. "
                            + "Your ticket " + registration.getTicketNumber() + " is no longer needed.");
        }
    }

    /** EVT-3: returns how many reminders were sent. */
    public int sendReminders(User caller, long eventId) {
        List<EventRegistration> registered = events.getRegistrations(caller, eventId);
        for (EventRegistration registration : registered) {
            CharityEvent event = registration.getEvent();
            notifications.notifyByPreference(registration.getUser().toRecipient(),
                    "Event reminder: " + event.getTitle(),
                    "A reminder that you are registered for " + event.getTitle() + ".\n" + details(event)
                            + "\nTicket: " + registration.getTicketNumber());
        }
        return registered.size();
    }

    private static String details(CharityEvent event) {
        String where = event.getLocation() == null || event.getLocation().isBlank() ? "" : " at " + event.getLocation();
        return "When: " + event.getStartsAt().format(WHEN) + where;
    }
}
