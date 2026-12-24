package com.fooddonation.view;

/** The top-level screens. Each one is an FXML file in resources/com/fooddonation/view. */
public enum View {
    LOGIN("login.fxml", "Sign in"),
    REGISTER("register.fxml", "Register as a donor"),
    REGISTER_VOLUNTEER("register-volunteer.fxml", "Register as a volunteer"),
    DONOR_PANEL("donor-panel.fxml", "Donor control panel"),
    COORDINATOR_PANEL("coordinator-panel.fxml", "Coordinator dashboard"),
    VOLUNTEER_PANEL("volunteer-panel.fxml", "Volunteer panel"),
    ADMIN_PANEL("admin-panel.fxml", "Admin panel");

    private final String fxml;
    private final String title;

    View(String fxml, String title) {
        this.fxml = fxml;
        this.title = title;
    }

    public String fxmlPath() {
        return "/com/fooddonation/view/" + fxml;
    }

    public String title() {
        return title;
    }
}
