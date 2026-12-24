package com.fooddonation.controller;

import com.fooddonation.model.user.User;
import com.fooddonation.service.AuthService;
import com.fooddonation.view.Controls;
import com.fooddonation.view.View;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/** Sign in by email. */
public class LoginController {
    private final AuthService auth;
    private final Session session;
    private final Navigator navigator;

    @FXML private TextField emailField;
    @FXML private Label message;
    @FXML private PasswordField passwordField;

    public LoginController(AuthService auth, Session session, Navigator navigator) {
        this.auth = auth;
        this.session = session;
        this.navigator = navigator;
    }

    @FXML
    private void signIn() {
        try {
            User user = auth.login(emailField.getText(), passwordField.getText());
            passwordField.clear();
            session.signIn(user);
            navigator.show(switch (user.getRole()) {
                case DONOR -> View.DONOR_PANEL;
                case COORDINATOR -> View.COORDINATOR_PANEL;
                case VOLUNTEER -> View.VOLUNTEER_PANEL;
                case ADMIN -> View.ADMIN_PANEL;
            });
        } catch (IllegalArgumentException | IllegalStateException e) {
            Controls.error(message, e);
        }
}

    @FXML
    private void register() {
        navigator.show(View.REGISTER);
    }

    @FXML
    private void registerVolunteer() {
        navigator.show(View.REGISTER_VOLUNTEER);
    }
}
