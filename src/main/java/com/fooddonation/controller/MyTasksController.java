package com.fooddonation.controller;

import com.fooddonation.service.VolunteerService;

/** My tasks page (VOL-2 · Owner: Ezz). Placeholder until the screen is built. */
public class MyTasksController implements Refreshable {
    private final VolunteerService volunteers;
    private final Session session;

    public MyTasksController(VolunteerService volunteers, Session session) {
        this.volunteers = volunteers;
        this.session = session;
    }

    @Override
    public void refresh() {
        // TODO Phase 2 (Ezz): load the page's data
    }
}
