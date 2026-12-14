package com.fooddonation.controller;

import com.fooddonation.facade.EventFacade;
import com.fooddonation.service.EventService;

/** Events page (EVT-2 · Owner: Mark). Placeholder until the screen is built. */
public class MyEventsController implements Refreshable {
    private final EventService events;
    private final EventFacade eventFacade;
    private final Session session;

    public MyEventsController(EventService events, EventFacade eventFacade, Session session) {
        this.events = events;
        this.eventFacade = eventFacade;
        this.session = session;
    }

    @Override
    public void refresh() {
        // TODO Phase 2 (Mark): load the page's data
    }
}
