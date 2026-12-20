package com.fooddonation.controller;

import com.fooddonation.service.VolunteerService;

import com.fooddonation.model.volunteer.Assignment;
import com.fooddonation.model.volunteer.AssignmentStatus;
import com.fooddonation.view.Controls;
import com.fooddonation.view.Formats;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class MyTasksController implements Refreshable {
    private final VolunteerService volunteers;
    private final Session session;

    @FXML private TableView<Assignment> table;
    @FXML private TableColumn<Assignment, String> task;
    @FXML private TableColumn<Assignment, String> donation;
    @FXML private TableColumn<Assignment, String> assigned;
    @FXML private TableColumn<Assignment, String> status;
    @FXML private Button startButton;
    @FXML private Button completeButton;
    @FXML private Label details;
    @FXML private Label message;

    public MyTasksController(VolunteerService volunteers, Session session) {
        this.volunteers = volunteers;
        this.session = session;
    }

    @FXML
    private void initialize() {
        Controls.column(task, a -> Formats.label(a.getTask()));
        Controls.column(donation, a -> "#" + a.getDonation().getId() + "  " + Formats.what(a.getDonation()));
        Controls.column(assigned, a -> Formats.dateTime(a.getAssignedAt()));
        Controls.column(status, a -> Formats.label(a.getStatus()));
        table.setPlaceholder(new Label("No tasks assigned yet."));
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, item) -> select(item));
        select(null);
    }

    private void select(Assignment item) {
        startButton.setDisable(item == null || item.getStatus() != AssignmentStatus.ASSIGNED);
        completeButton.setDisable(item == null || item.getStatus() != AssignmentStatus.IN_PROGRESS);
        String pickup = item == null ? "" : Formats.pickup(item.getDonation());
        details.setText(pickup.isBlank() ? "" : "Pickup: " + pickup);
    }

    @Override
    public void refresh() {
        Controls.clear(message);
        table.getItems().clear();
        try {
            table.getItems().setAll(volunteers.getMyAssignments(session.getUser()));
        } catch (IllegalStateException | SecurityException e) {
            Controls.error(message, e);
        }
    }

    @FXML
    private void start() {
        changeStatus(true);
    }

    @FXML
    private void complete() {
        changeStatus(false);
    }

    private void changeStatus(boolean starting) {
        Assignment selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        try {
            if (starting) {
                volunteers.startAssignment(session.getUser(), selected.getId());
            } else {
                volunteers.completeAssignment(session.getUser(), selected.getId());
            }
            refresh();
            table.getItems().stream().filter(a -> a.getId() == selected.getId()).findFirst()
                    .ifPresent(a -> table.getSelectionModel().select(a));
        } catch (IllegalArgumentException | IllegalStateException | SecurityException e) {
            refresh();
            Controls.error(message, e);
        }
    }
}
