package com.fooddonation.controller;

import com.fooddonation.facade.EventFacade;
import com.fooddonation.service.EventService;

/** Events page (EVT-1..4 · Owner: Mark). Placeholder until the screen is built. */
public class EventsController implements Refreshable {
    private final EventService events;
    private final EventFacade eventFacade;
    private final Session session;

    public EventsController(EventService events, EventFacade eventFacade, Session session) {
        this.events = events;
        this.eventFacade = eventFacade;
        this.session = session;
    }

    @Override
    public void refresh() {
        // TODO Phase 2 (Mark): load the page's data
    }
}
