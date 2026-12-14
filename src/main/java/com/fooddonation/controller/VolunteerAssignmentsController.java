package com.fooddonation.controller;

import com.fooddonation.service.DonationOperations;
import com.fooddonation.service.VolunteerService;

/** Volunteers page (VOL-1, VOL-2, VOL-4 · Owner: Ezz). Placeholder until the screen is built. */
public class VolunteerAssignmentsController implements Refreshable {
    private final VolunteerService volunteers;
    private final DonationOperations donations;
    private final Session session;

    public VolunteerAssignmentsController(VolunteerService volunteers, DonationOperations donations, Session session) {
        this.volunteers = volunteers;
        this.donations = donations;
        this.session = session;
    }

    @Override
    public void refresh() {
        // TODO Phase 2 (Ezz): load the page's data
    }
}
