package com.fooddonation.controller;

import com.fooddonation.service.DonationOperations;
import com.fooddonation.service.VolunteerService;

import com.fooddonation.model.donation.Donation;
import com.fooddonation.model.donation.FoodDonation;
import com.fooddonation.model.lookup.DonationStatus;
import com.fooddonation.model.user.Volunteer;
import com.fooddonation.model.volunteer.Assignment;
import com.fooddonation.model.volunteer.AssignmentStatus;
import com.fooddonation.model.volunteer.TaskType;
import com.fooddonation.view.Controls;
import com.fooddonation.view.Formats;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class VolunteerAssignmentsController implements Refreshable {
    private final VolunteerService volunteers;
    private final DonationOperations donations;
    private final Session session;

    @FXML private ComboBox<TaskType> task;
    @FXML private ComboBox<Donation> donation;
    @FXML private ComboBox<Volunteer> volunteer;
    @FXML private Label details;
    @FXML private Button assignButton;
    @FXML private TableView<Assignment> table;
    @FXML private TableColumn<Assignment, String> who;
    @FXML private TableColumn<Assignment, String> what;
    @FXML private TableColumn<Assignment, String> action;
    @FXML private TableColumn<Assignment, String> status;
    @FXML private Label message;

    public VolunteerAssignmentsController(VolunteerService volunteers, DonationOperations donations, Session session) {
        this.volunteers = volunteers;
        this.donations = donations;
        this.session = session;
    }

    @FXML
    private void initialize() {
        Controls.showAs(task, Formats::label);
        Controls.showAs(donation, this::donationLabel);
        Controls.showAs(volunteer, v -> v.getName() + " (#" + v.getId() + ")");
        Controls.column(who, a -> a.getVolunteer().getName());
        Controls.column(what, a -> donationLabel(a.getDonation()));
        Controls.column(action, a -> Formats.label(a.getTask()));
        Controls.column(status, a -> Formats.label(a.getStatus()));
        table.setPlaceholder(new Label("No assignments yet."));
        task.getItems().setAll(TaskType.values());
        task.setValue(TaskType.PICKUP);
        task.valueProperty().addListener((obs, old, value) -> refresh());
        donation.valueProperty().addListener((obs, old, value) -> suggest());
        volunteer.valueProperty().addListener((obs, old, value) -> showDetails());
        assignButton.disableProperty().bind(volunteer.valueProperty().isNull().or(donation.valueProperty().isNull()));
    }

    private String donationLabel(Donation item) {
        return "#" + item.getId() + "  " + Formats.what(item);
    }

    @Override
    public void refresh() {
        Controls.clear(message);
        donation.setValue(null);
        volunteer.setValue(null);
        donation.getItems().clear();
        table.getItems().clear();
        try {
            table.getItems().setAll(volunteers.getAllAssignments(session.getUser()));
            donation.getItems().setAll(donations.getAllDonations(session.getUser()).stream()
                    .filter(d -> d.getBaseDonation() instanceof FoodDonation)
                    .filter(d -> task.getValue() == TaskType.DELIVERY ? readyForDelivery(d)
                            : DonationStatus.APPROVED.equals(Formats.status(d)))
                    .filter(d -> !assigned(d, task.getValue()))
                    .toList());
        } catch (IllegalStateException | SecurityException e) {
            Controls.error(message, e);
        }
    }

    /** One pickup and one delivery per donation, so a donation leaves the list once its task is given out. */
    private boolean assigned(Donation item, TaskType type) {
        return table.getItems().stream()
                .anyMatch(a -> a.getDonation().getId() == item.getId() && a.getTask() == type);
    }

    /** Picked up already, or approved with its pickup task completed by a volunteer. */
    private boolean readyForDelivery(Donation item) {
        return DonationStatus.PICKED_UP.equals(Formats.status(item))
                || DonationStatus.APPROVED.equals(Formats.status(item)) && table.getItems().stream()
                .anyMatch(a -> a.getDonation().getId() == item.getId() && a.getTask() == TaskType.PICKUP
                        && a.getStatus() == AssignmentStatus.COMPLETE);
    }

    private void suggest() {
        volunteer.setValue(null);
        volunteer.getItems().clear();
        Controls.clear(message);
        showDetails();
        if (donation.getValue() == null) {
            return;
        }
        try {
            volunteer.getItems().setAll(volunteers.suggestVolunteers(session.getUser(), donation.getValue(), task.getValue()));
            if (volunteer.getItems().isEmpty()) {
                message.setText("No active volunteers match this task.");
            }
        } catch (IllegalArgumentException | IllegalStateException | SecurityException e) {
            Controls.error(message, e);
        }
    }

    private void showDetails() {
        Volunteer selected = volunteer.getValue();
        String pickup = donation.getValue() == null ? "" : Formats.pickup(donation.getValue());
        String text = pickup.isBlank() ? "" : "Pickup: " + pickup;
        if (selected != null) {
            String available = selected.getAvailability();
            text += (text.isEmpty() ? "" : "\n") + selected.getSkills() + "   Availability: "
                    + (available.isBlank() ? "Not provided" : available);
        }
        details.setText(text);
    }

    @FXML
    private void assign() {
        try {
            Assignment saved = volunteers.assign(session.getUser(), volunteer.getValue().getId(),
                    donation.getValue().getId(), task.getValue());
            table.getItems().add(0, saved);
            table.scrollTo(0);
            donation.setValue(null);
            donation.getItems().removeIf(d -> d.getId() == saved.getDonation().getId());
            Controls.ok(message, "Assigned to " + saved.getVolunteer().getName() + ".");
        } catch (IllegalArgumentException | IllegalStateException | SecurityException e) {
            Controls.error(message, e);
        }
    }
}
