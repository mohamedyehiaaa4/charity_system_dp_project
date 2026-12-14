package com.fooddonation.model.event;

import java.time.LocalDateTime;

/** EVT-1: an event the charity organizes. Named CharityEvent so it isn't confused with DonationEvent. */
public class CharityEvent {
    private long id;
    private String title;
    private CharityEventType type;
    private LocalDateTime startsAt;
    private String location;
    private int capacity;
    private String description;
    private boolean cancelled;

    public CharityEvent() {
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public CharityEventType getType() {
        return type;
    }

    public void setType(CharityEventType type) {
        this.type = type;
    }

    public LocalDateTime getStartsAt() {
        return startsAt;
    }

    public void setStartsAt(LocalDateTime startsAt) {
        this.startsAt = startsAt;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isCancelled() {
        return cancelled;
    }

    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }
}
