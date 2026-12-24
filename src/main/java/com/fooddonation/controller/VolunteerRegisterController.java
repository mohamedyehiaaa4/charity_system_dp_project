package com.fooddonation.controller;

import com.fooddonation.model.user.Volunteer;
import com.fooddonation.notification.ChannelType;
import com.fooddonation.service.AuthService;
import com.fooddonation.view.Controls;
import com.fooddonation.view.Formats;
import com.fooddonation.view.View;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/** VOL-1: a volunteer creates their own account, with their own password, and goes straight to their panel. */
public class VolunteerRegisterController {
    private final AuthService auth;
    private final Session session;
    private final Navigator navigator;

    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmField;
    @FXML private TextField phoneField;
    @FXML private TextField addressField;
    @FXML private ComboBox<ChannelType> channelBox;
    @FXML private Label message;

    public VolunteerRegisterController(AuthService auth, Session session, Navigator navigator) {
        this.auth = auth;
        this.session = session;
        this.navigator = navigator;
    }

    @FXML
    private void initialize() {
        channelBox.getItems().setAll(ChannelType.values());
        channelBox.setValue(ChannelType.IN_APP);
        Controls.showAs(channelBox, Formats::label);
    }

    @FXML
    private void register() {
        try {
            if (!passwordField.getText().equals(confirmField.getText())) {
                throw new IllegalArgumentException("The passwords don't match");
            }
            Volunteer volunteer = auth.registerVolunteer(nameField.getText(), emailField.getText(),
                    passwordField.getText(), phoneField.getText(), addressField.getText(), channelBox.getValue());
            session.signIn(volunteer);
            navigator.show(View.VOLUNTEER_PANEL);
        } catch (IllegalArgumentException e) {
            Controls.error(message, e);
        }
    }

    @FXML
    private void back() {
        navigator.show(View.LOGIN);
    }
}
