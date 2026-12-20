package com.fooddonation.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Tab;

import java.util.Map;

/** The volunteer control panel (VOL-2, VOL-3, EVT-2). Each tab has its own controller (fx:include). Owner of the panel: Ezz. */
public class VolunteerPanelController extends PanelController {
    @FXML private Tab skillsTab;
    @FXML private VolunteerSkillsController skillsController;
    @FXML private Tab tasksTab;
    @FXML private Tab hoursTab;
    @FXML private Tab eventsTab;
    @FXML private Tab inboxTab;
    @FXML private Tab logTab;
    @FXML private Tab profileTab;

    @FXML private MyTasksController tasksController;
    @FXML private VolunteerHoursController hoursController;
    @FXML private MyEventsController eventsController;
    @FXML private InboxController inboxController;
    @FXML private MessageLogController logController;
    @FXML private ProfileController profileController;

    public VolunteerPanelController(Session session, Navigator navigator) {
        super(session, navigator);
    }

    @Override
    protected Map<Tab, Refreshable> tabControllers() {
        return Map.of(tasksTab, tasksController, hoursTab, hoursController, eventsTab, eventsController,
                inboxTab, inboxController, logTab, logController, profileTab, profileController,
                skillsTab, skillsController);
    }
}
