package com.fooddonation.controller;

import com.fooddonation.service.VolunteerService;

import com.fooddonation.model.volunteer.VolunteerHours;
import java.math.BigDecimal;
import java.time.LocalDate;
import com.fooddonation.view.Controls;
import com.fooddonation.view.Formats;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class VolunteerHoursController implements Refreshable {
    private final VolunteerService volunteers;
    private final Session session;

    @FXML private DatePicker workDate;
    @FXML private TextField hours;
    @FXML private TextField description;
    @FXML private Label total;
    @FXML private Button certificateButton;
    @FXML private Label message;
    @FXML private TableView<VolunteerHours> table;
    @FXML private TableColumn<VolunteerHours, String> dateColumn;
    @FXML private TableColumn<VolunteerHours, String> hoursColumn;
    @FXML private TableColumn<VolunteerHours, String> descriptionColumn;

    public VolunteerHoursController(VolunteerService volunteers, Session session) {
        this.volunteers = volunteers;
        this.session = session;
    }

    @FXML
    private void initialize() {
        Controls.column(dateColumn, entry -> Formats.date(entry.getWorkDate()));
        Controls.column(hoursColumn, entry -> number(entry.getHours()));
        Controls.column(descriptionColumn, VolunteerHours::getDescription);
        table.setPlaceholder(new Label("Your logged hours will appear here."));
        workDate.setValue(LocalDate.now());
    }

    private String number(double value) {
        return BigDecimal.valueOf(value).stripTrailingZeros().toPlainString();
    }

    @Override
    public void refresh() {
        Controls.clear(message);
        table.getItems().clear();
        total.setText("");
        certificateButton.setDisable(true);
        try {
            table.getItems().setAll(volunteers.getMyHours(session.getUser()));
            double logged = volunteers.totalHours(session.getUser().getId());
            total.setText("Total hours: " + number(logged));
            certificateButton.setDisable(logged <= 0);
        } catch (IllegalStateException | SecurityException e) {
            Controls.error(message, e);
        }
    }

    @FXML
    private void showCertificate() {
        try {
            Controls.showDocument(certificateButton, "Volunteer certificate",
                    volunteers.certificate(session.getUser()));
        } catch (IllegalStateException | SecurityException e) {
            Controls.error(message, e);
        }
    }

    @FXML
    private void logHours() {
        try {
            double amount = Double.parseDouble(hours.getText().trim());
            volunteers.logHours(session.getUser(), workDate.getValue(), amount, description.getText());
            hours.clear();
            description.clear();
            refresh();
        } catch (NumberFormatException e) {
            Controls.error(message, new IllegalArgumentException("Enter hours as a number, for example 1.5."));
        } catch (IllegalArgumentException | IllegalStateException | SecurityException e) {
            Controls.error(message, e);
        }
    }
}
