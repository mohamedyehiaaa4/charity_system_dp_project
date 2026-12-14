package com.fooddonation.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Tab;

import java.util.Map;

/** The admin control panel (ADM-1). Each tab has its own controller (fx:include). Owner of the panel: Jana. */
public class AdminPanelController extends PanelController {
    @FXML private Tab usersTab;
    @FXML private Tab auditTab;
    @FXML private Tab inboxTab;
    @FXML private Tab logTab;
    @FXML private Tab profileTab;

    @FXML private UserManagementController usersController;
    @FXML private AuditLogController auditController;
    @FXML private InboxController inboxController;
    @FXML private MessageLogController logController;
    @FXML private ProfileController profileController;

    public AdminPanelController(Session session, Navigator navigator) {
        super(session, navigator);
    }

    @Override
    protected Map<Tab, Refreshable> tabControllers() {
        return Map.of(usersTab, usersController, auditTab, auditController, inboxTab, inboxController, logTab, logController, profileTab, profileController);
    }
}
