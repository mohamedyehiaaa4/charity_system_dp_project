package com.fooddonation.controller;

import com.fooddonation.model.user.Admin;
import com.fooddonation.model.user.Coordinator;
import com.fooddonation.model.user.Donor;
import com.fooddonation.model.user.DonorType;
import com.fooddonation.model.user.Role;
import com.fooddonation.model.user.User;
import com.fooddonation.model.user.Volunteer;
import com.fooddonation.notification.ChannelType;
import com.fooddonation.service.UserAdministration;
import com.fooddonation.view.Controls;
import com.fooddonation.view.Formats;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.Locale;

/** Users page (ADM-1). Every call goes through AdminServiceProxy, which lets only an active admin in. */
public class UserManagementController implements Refreshable {
    private final UserAdministration users;
    private final Session session;

    @FXML private TableView<User> table;
    @FXML private TableColumn<User, String> nameColumn;
    @FXML private TableColumn<User, String> emailColumn;
    @FXML private TableColumn<User, String> roleColumn;
    @FXML private TableColumn<User, String> statusColumn;
    @FXML private Label countLabel;
    @FXML private Button activeButton;
    @FXML private Button saveButton;
    @FXML private Label formTitle;
    @FXML private Label formSubtitle;
    @FXML private Label passwordHint;
    @FXML private VBox donorTypeField;
    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private TextField addressField;
    @FXML private ComboBox<Role> roleBox;
    @FXML private ComboBox<DonorType> donorTypeBox;
    @FXML private ComboBox<ChannelType> channelBox;
    @FXML private Label message;

    public UserManagementController(UserAdministration users, Session session) {
        this.users = users;
        this.session = session;
    }

    @FXML
    private void initialize() {
        Controls.column(nameColumn, User::getName);
        Controls.column(emailColumn, User::getEmail);
        Controls.nodeColumn(roleColumn, u -> Controls.styled(Formats.label(u.getRole()),
                "badge", "r-" + u.getRole().name().toLowerCase(Locale.ROOT)));
        Controls.nodeColumn(statusColumn, u -> u.isActive()
                ? Controls.styled("Active", "badge", "s-delivered")
                : Controls.styled("Deactivated", "badge", "s-rejected"));

        roleBox.getItems().setAll(Role.values());
        Controls.showAs(roleBox, Formats::label);
        donorTypeBox.getItems().setAll(DonorType.values());
        Controls.showAs(donorTypeBox, Formats::label);
        channelBox.getItems().setAll(ChannelType.values());
        Controls.showAs(channelBox, Formats::label);
        // donor type only means something for donors
        roleBox.valueProperty().addListener((obs, old, role) -> {
            donorTypeField.setVisible(role == Role.DONOR);
            donorTypeField.setManaged(role == Role.DONOR);
        });

        // the banner takes no space until there is something to say
        message.visibleProperty().bind(message.textProperty().isNotEmpty());
        message.managedProperty().bind(message.textProperty().isNotEmpty());

        table.setPlaceholder(new Label("No users."));
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, user) -> show(user));
        show(null);
    }

    @Override
    public void refresh() {
        User selected = table.getSelectionModel().getSelectedItem();
        try {
            table.getItems().setAll(users.getAllUsers(session.getUser()));
            long active = table.getItems().stream().filter(User::isActive).count();
            countLabel.setText(table.getItems().size() + " users · " + active + " active");
        } catch (SecurityException e) {
            Controls.error(message, e);
            return;
        }
        if (selected != null) {
            select(selected.getId());
        }
    }

    @FXML
    private void newUser() {
        table.getSelectionModel().clearSelection();
        show(null);
        Controls.clear(message);
        nameField.requestFocus();
    }

    /** Puts back what is saved: the selected user's details, or an empty form. */
    @FXML
    private void cancel() {
        show(table.getSelectionModel().getSelectedItem());
        Controls.clear(message);
    }

    @FXML
    private void save() {
        User selected = table.getSelectionModel().getSelectedItem();
        User caller = session.getUser();
        try {
            if (selected == null) {
                if (roleBox.getValue() == null) {
                    throw new IllegalArgumentException("Choose a role");
                }
                User created = users.createUser(caller, fromForm(roleBox.getValue(), 0));
                refresh();
                select(created.getId());
                Controls.ok(message, "✓ " + created.getName() + " was added as "
                        + article(created.getRole()) + ". They set their password when they first sign in.");
            } else {
                // details are saved under the current role first, then the role changes
                users.updateUser(caller, fromForm(selected.getRole(), selected.getId()));
                Role newRole = roleBox.getValue();
                boolean roleChanged = newRole != selected.getRole();
                if (roleChanged) {
                    users.changeRole(caller, selected.getId(), newRole);
                }
                refresh();
                Controls.ok(message, roleChanged
                        ? "✓ Saved. " + nameField.getText().trim() + " is now " + article(newRole) + "."
                        : "✓ Saved the changes to " + nameField.getText().trim() + ".");
            }
        } catch (IllegalArgumentException | IllegalStateException | SecurityException e) {
            Controls.error(message, e);
        }
    }

    @FXML
    private void toggleActive() {
        User selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        try {
            users.setActive(session.getUser(), selected.getId(), !selected.isActive());
            refresh();
            // selected still holds the state from before the change
            Controls.ok(message, selected.isActive()
                    ? "✓ " + selected.getName() + " was deactivated and can no longer sign in."
                    : "✓ " + selected.getName() + " was reactivated and can sign in again.");
        } catch (IllegalArgumentException | IllegalStateException | SecurityException e) {
            Controls.error(message, e);
        }
    }

    private void show(User user) {
        boolean creating = user == null;
        formTitle.setText(creating ? "New user" : user.getName());
        formSubtitle.setText(creating ? "Fill in the details, then press Create user."
                : (user.isActive() ? "Active " : "Deactivated ") + Formats.label(user.getRole()).toLowerCase(Locale.ROOT)
                  + " · " + user.getEmail());
        saveButton.setText(creating ? "Create user" : "Save changes");
        passwordHint.setVisible(creating);
        passwordHint.setManaged(creating);
        nameField.setText(user == null ? "" : user.getName());
        emailField.setText(user == null ? "" : user.getEmail());
        phoneField.setText(user == null ? "" : user.getPhone());
        addressField.setText(user == null ? "" : user.getAddress());
        roleBox.setValue(user == null ? Role.COORDINATOR : user.getRole());
        donorTypeBox.setValue(user instanceof Donor donor ? donor.getDonorType() : DonorType.INDIVIDUAL);
        channelBox.setValue(user == null ? ChannelType.IN_APP : user.getPreferredChannel());
        activeButton.setVisible(!creating);
        activeButton.setManaged(!creating);
        activeButton.setText(!creating && !user.isActive() ? "Reactivate" : "Deactivate");
        activeButton.getStyleClass().remove("danger");
        if (!creating && user.isActive()) {
            activeButton.getStyleClass().add("danger");
        }
    }

    /** "a coordinator", "an admin". */
    private static String article(Role role) {
        String name = Formats.label(role).toLowerCase(Locale.ROOT);
        return ("aeiou".indexOf(name.charAt(0)) >= 0 ? "an " : "a ") + name;
    }

    private void select(long id) {
        table.getItems().stream().filter(u -> u.getId() == id).findFirst()
                .ifPresent(u -> table.getSelectionModel().select(u));
    }

    private User fromForm(Role role, long id) {
        User user = switch (role) {
            case DONOR -> {
                Donor donor = new Donor();
                donor.setDonorType(donorTypeBox.getValue());
                yield donor;
            }
            case COORDINATOR -> new Coordinator();
            case VOLUNTEER -> new Volunteer();
            case ADMIN -> new Admin();
        };
        user.setId(id);
        user.setName(nameField.getText());
        user.setEmail(emailField.getText());
        user.setPhone(phoneField.getText());
        user.setAddress(addressField.getText());
        user.setPreferredChannel(channelBox.getValue());
        return user;
    }
}