package com.fooddonation.controller;

import com.fooddonation.service.UserAdministration;

/** Users page (ADM-1 · Owner: Jana). Placeholder until the screen is built. */
public class UserManagementController implements Refreshable {
    private final UserAdministration users;
    private final Session session;

    public UserManagementController(UserAdministration users, Session session) {
        this.users = users;
        this.session = session;
    }

    @Override
    public void refresh() {
        // TODO Phase 2 (Jana): load the page's data
    }
}
