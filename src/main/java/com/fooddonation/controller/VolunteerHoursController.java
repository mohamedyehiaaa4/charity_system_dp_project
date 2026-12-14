package com.fooddonation.controller;

import com.fooddonation.service.VolunteerService;

/** Hours & certificate page (VOL-3 · Owner: Ezz). Placeholder until the screen is built. */
public class VolunteerHoursController implements Refreshable {
    private final VolunteerService volunteers;
    private final Session session;

    public VolunteerHoursController(VolunteerService volunteers, Session session) {
        this.volunteers = volunteers;
        this.session = session;
    }

    @Override
    public void refresh() {
        // TODO Phase 2 (Ezz): load the page's data
    }
}
