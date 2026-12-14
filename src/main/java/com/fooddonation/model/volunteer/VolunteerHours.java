package com.fooddonation.model.volunteer;

import java.time.LocalDate;

/** VOL-3: hours a volunteer worked on one day. */
public class VolunteerHours {
    private long id;
    private long volunteerId;
    private LocalDate workDate;
    private double hours;
    private String description;

    public VolunteerHours() {
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getVolunteerId() {
        return volunteerId;
    }

    public void setVolunteerId(long volunteerId) {
        this.volunteerId = volunteerId;
    }

    public LocalDate getWorkDate() {
        return workDate;
    }

    public void setWorkDate(LocalDate workDate) {
        this.workDate = workDate;
    }

    public double getHours() {
        return hours;
    }

    public void setHours(double hours) {
        this.hours = hours;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
