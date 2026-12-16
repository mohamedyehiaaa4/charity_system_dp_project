package com.fooddonation.controller;

import com.fooddonation.model.user.Admin;
import com.fooddonation.model.user.Coordinator;
import com.fooddonation.model.user.Donor;
import com.fooddonation.model.user.DonorType;
import com.fooddonation.model.user.User;
import com.fooddonation.model.user.Volunteer;
import com.fooddonation.notification.ChannelType;
import com.fooddonation.service.AuthService;
import com.fooddonation.view.Controls;
import com.fooddonation.view.Formats;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;

/** DON-8 and COM-2: view and update the profile, including the notification channel. */
public class ProfileController implements Refreshable {
    private final AuthService auth;
    private final Session session;

    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private TextField addressField;
    @FXML private Pane donorTypeRow;
    @FXML private ComboBox<DonorType> donorTypeBox;
    @FXML private ComboBox<ChannelType> channelBox;
    @FXML private Label message;
    @FXML private Label roleLabel;
    @FXML private PasswordField currentPasswordField;
    @FXML private PasswordField newPasswordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Label passwordMessage;

    public ProfileController(AuthService auth, Session session) {
        this.auth = auth;
        this.session = session;
    }

    @FXML
    private void initialize() {
        donorTypeBox.getItems().setAll(DonorType.values());
        Controls.showAs(donorTypeBox, Formats::label);
        channelBox.getItems().setAll(ChannelType.values());
        Controls.showAs(channelBox, Formats::label);
        // the banners take no space until there is something to say
        for (Label banner : new Label[] {message, passwordMessage}) {
            banner.visibleProperty().bind(banner.textProperty().isNotEmpty());
            banner.managedProperty().bind(banner.textProperty().isNotEmpty());
        }
    }

    @Override
    public void refresh() {
        User user = session.getUser();
        roleLabel.setText("Signed in as " + Formats.label(user.getRole()).toLowerCase(java.util.Locale.ROOT));
        nameField.setText(user.getName());
        emailField.setText(user.getEmail());
        phoneField.setText(user.getPhone());
        addressField.setText(user.getAddress());
        channelBox.setValue(user.getPreferredChannel());
        boolean donor = user instanceof Donor;
        donorTypeRow.setVisible(donor);
        donorTypeRow.setManaged(donor);
        if (user instanceof Donor d) {
            donorTypeBox.setValue(d.getDonorType());
        }
        Controls.clear(message);
        Controls.clear(passwordMessage);
    }

    @FXML
    private void save() {
        // edit a copy, so a rejected change doesn't leave the signed-in user half updated
        User changed = copyWithFormValues(session.getUser());
        try {
            auth.updateProfile(changed);
            session.signIn(changed);
            Controls.ok(message, "✓ Your details were saved. New messages go by "
                    + Formats.label(changed.getPreferredChannel()).toLowerCase(java.util.Locale.ROOT) + ".");
        } catch (IllegalArgumentException e) {
            Controls.error(message, e);
        }
    }

    private User copyWithFormValues(User user) {
        User copy;
        if (user instanceof Donor) {
            Donor donor = new Donor();
            donor.setDonorType(donorTypeBox.getValue());
            copy = donor;
        } else if (user instanceof Volunteer volunteer) {
            Volunteer copyVolunteer = new Volunteer();
            copyVolunteer.setSkills(volunteer.getSkills());
            copyVolunteer.setAvailability(volunteer.getAvailability());
            copy = copyVolunteer;
        } else if (user instanceof Admin) {
            copy = new Admin();
        } else {
            copy = new Coordinator();
        }
        copy.setId(user.getId());
        copy.setActive(user.isActive());
        copy.setName(nameField.getText());
        copy.setEmail(emailField.getText());
        copy.setPhone(phoneField.getText());
        copy.setAddress(addressField.getText());
        copy.setPreferredChannel(channelBox.getValue());
        return copy;
    }

    @FXML
    private void changePassword() {
        try {
            if (!newPasswordField.getText().equals(confirmPasswordField.getText())) {
                throw new IllegalArgumentException("The new passwords don't match");
            }
            auth.changePassword(session.getUser(), currentPasswordField.getText(), newPasswordField.getText());
            currentPasswordField.clear();
            newPasswordField.clear();
            confirmPasswordField.clear();
            Controls.ok(passwordMessage, "✓ Password changed. Use the new one next time you sign in.");
        } catch (IllegalArgumentException e) {
            Controls.error(passwordMessage, e);
        }
    }
}
