package com.fooddonation.model.event;

import com.fooddonation.model.user.User;
import java.time.LocalDateTime;

/** EVT-2: a user's registration (ticket) for an event, and attendance. */
public class EventRegistration {
    private long id;
    private CharityEvent event;
    private User user;
    private String ticketNumber;
    private LocalDateTime registeredAt;
    private boolean attended;

    public EventRegistration() {
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public CharityEvent getEvent() {
        return event;
    }

    public void setEvent(CharityEvent event) {
        this.event = event;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getTicketNumber() {
        return ticketNumber;
    }

    public void setTicketNumber(String ticketNumber) {
        this.ticketNumber = ticketNumber;
    }

    public LocalDateTime getRegisteredAt() {
        return registeredAt;
    }

    public void setRegisteredAt(LocalDateTime registeredAt) {
        this.registeredAt = registeredAt;
    }

    public boolean isAttended() {
        return attended;
    }

    public void setAttended(boolean attended) {
        this.attended = attended;
    }
}
