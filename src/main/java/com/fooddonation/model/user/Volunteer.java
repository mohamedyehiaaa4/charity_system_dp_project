package com.fooddonation.model.user;

import com.fooddonation.notification.ChannelType;

import java.util.ArrayList;
import java.util.List;

/**
 * VOL-1: a volunteer account. Name, email and channel are in the users table; skills and
 * availability are in volunteer_profiles and are loaded by VolunteerRepository (owner: Ezz).
 */
public class Volunteer extends User {
    private List<Skill> skills = new ArrayList<>();
    private String availability = "";

    public Volunteer() {
        super(Role.VOLUNTEER);
    }

    public Volunteer(String name, String email, String phone, String address, ChannelType preferredChannel) {
        super(name, email, phone, address, Role.VOLUNTEER, preferredChannel);
    }

    public List<Skill> getSkills() {
        return skills;
    }

    public void setSkills(List<Skill> skills) {
        this.skills = skills == null ? new ArrayList<>() : new ArrayList<>(skills);
    }

    public String getAvailability() {
        return availability;
    }

    public void setAvailability(String availability) {
        this.availability = availability;
    }
}
