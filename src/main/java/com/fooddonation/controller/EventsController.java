package com.fooddonation.controller;

import com.fooddonation.facade.EventFacade;
import com.fooddonation.model.event.CharityEvent;
import com.fooddonation.model.event.CharityEventType;
import com.fooddonation.model.event.EventRegistration;
import com.fooddonation.service.EventService;
import com.fooddonation.view.Controls;
import com.fooddonation.view.Formats;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

/**
 * Events page for the coordinator (EVT-1..4, owner: Mark). Reads come from EventService;
 * every action that sends a message goes through EventFacade.
 */
public class EventsController implements Refreshable {
    private final EventService events;
    private final EventFacade eventFacade;
    private final Session session;

    @FXML private Label countLabel;
    @FXML private TableView<CharityEvent> table;
    @FXML private TableColumn<CharityEvent, String> titleColumn;
    @FXML private TableColumn<CharityEvent, String> typeColumn;
    @FXML private TableColumn<CharityEvent, String> whenColumn;
    @FXML private TableColumn<CharityEvent, String> capacityColumn;
    @FXML private TableColumn<CharityEvent, String> statusColumn;

    @FXML private Label registrationsTitle;
    @FXML private Button remindButton;
    @FXML private TableView<EventRegistration> registrationsTable;
    @FXML private TableColumn<EventRegistration, String> personColumn;
    @FXML private TableColumn<EventRegistration, String> ticketColumn;
    @FXML private TableColumn<EventRegistration, String> registeredColumn;
    @FXML private TableColumn<EventRegistration, String> attendedColumn;

    @FXML private Label formTitle;
    @FXML private Label formSubtitle;
    @FXML private TextField titleField;
    @FXML private ComboBox<CharityEventType> typeBox;
    @FXML private DatePicker datePicker;
    @FXML private TextField timeField;
    @FXML private TextField locationField;
    @FXML private TextField capacityField;
    @FXML private TextArea descriptionArea;
    @FXML private Button saveButton;
    @FXML private Button cancelEventButton;
    @FXML private Label message;

    public EventsController(EventService events, EventFacade eventFacade, Session session) {
        this.events = events;
        this.eventFacade = eventFacade;
        this.session = session;
    }

    @FXML
    private void initialize() {
        Controls.column(titleColumn, CharityEvent::getTitle);
        Controls.column(typeColumn, event -> Formats.label(event.getType()));
        Controls.column(whenColumn, event -> Formats.dateTime(event.getStartsAt()));
        Controls.column(capacityColumn, event -> event.getCapacity() == 0 ? "Unlimited" : String.valueOf(event.getCapacity()));
        Controls.nodeColumn(statusColumn, event -> event.isCancelled()
                ? Controls.styled("Cancelled", "badge", "s-rejected")
                : Controls.styled("Scheduled", "badge", "s-approved"));
        table.setPlaceholder(new Label("No events yet."));

        Controls.column(personColumn, registration -> registration.getUser().getName());
        Controls.column(ticketColumn, EventRegistration::getTicketNumber);
        Controls.column(registeredColumn, registration -> Formats.dateTime(registration.getRegisteredAt()));
        Controls.nodeColumn(attendedColumn, this::attendedBox);
        registrationsTable.setPlaceholder(new Label("Select an event to see who registered."));

        Controls.showAs(typeBox, Formats::label);
        typeBox.getItems().setAll(CharityEventType.values());
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, event) -> show(event));
    }

    @Override
    public void refresh() {
        Controls.clear(message);
        try {
            table.getItems().setAll(events.getAll());
            countLabel.setText(table.getItems().size() + " events");
        } catch (IllegalStateException | SecurityException e) {
            Controls.error(message, e);
        }
        newEvent();
    }

    /** Clears the selection and the form, ready for a new event. */
    @FXML
    private void newEvent() {
        table.getSelectionModel().clearSelection();
        show(null);
    }

    private void show(CharityEvent event) {
        Controls.clear(message);
        boolean editable = event == null || !event.isCancelled();
        formTitle.setText(event == null ? "New event" : event.getTitle());
        formSubtitle.setText(event == null ? "Fill in the details and create the event."
                : event.isCancelled() ? "This event is cancelled." : "Edit the details and save.");
        titleField.setText(event == null ? "" : event.getTitle());
        typeBox.setValue(event == null ? CharityEventType.FOOD_DRIVE : event.getType());
        datePicker.setValue(event == null ? null : event.getStartsAt().toLocalDate());
        timeField.setText(event == null ? "" : event.getStartsAt().toLocalTime().format(Formats.TIME));
        locationField.setText(event == null || event.getLocation() == null ? "" : event.getLocation());
        capacityField.setText(event == null ? "0" : String.valueOf(event.getCapacity()));
        descriptionArea.setText(event == null || event.getDescription() == null ? "" : event.getDescription());
        saveButton.setText(event == null ? "Create event" : "Save changes");
        saveButton.setDisable(!editable);
        cancelEventButton.setVisible(event != null);
        cancelEventButton.setDisable(!editable);
        remindButton.setDisable(event == null || event.isCancelled());
        loadRegistrations(event);
    }

    private void loadRegistrations(CharityEvent event) {
        registrationsTable.getItems().clear();
        registrationsTitle.setText("Registrations");
        if (event == null) {
            return;
        }
        try {
            registrationsTable.getItems().setAll(events.getRegistrations(session.getUser(), event.getId()));
            registrationsTitle.setText("Registrations (" + registrationsTable.getItems().size() + ")");
        } catch (IllegalArgumentException | IllegalStateException | SecurityException e) {
            Controls.error(message, e);
        }
    }

    private CheckBox attendedBox(EventRegistration registration) {
        CheckBox box = new CheckBox();
        box.setSelected(registration.isAttended());
        box.setOnAction(e -> {
            try {
                events.markAttendance(session.getUser(), registration.getId(), box.isSelected());
                registration.setAttended(box.isSelected());
            } catch (IllegalStateException | SecurityException ex) {
                box.setSelected(registration.isAttended());
                Controls.error(message, ex);
            }
        });
        return box;
    }

    @FXML
    private void save() {
        CharityEvent selected = table.getSelectionModel().getSelectedItem();
        try {
            CharityEvent event = readForm();
            if (selected == null) {
                CharityEvent created = events.createEvent(session.getUser(), event);
                reloadAndSelect(created.getId());
                Controls.ok(message, "Event created.");
            } else {
                event.setId(selected.getId());
                events.updateEvent(session.getUser(), event);
                reloadAndSelect(selected.getId());
                Controls.ok(message, "Changes saved.");
            }
        } catch (IllegalArgumentException | IllegalStateException | SecurityException e) {
            Controls.error(message, e);
        }
    }

    @FXML
    private void cancelEvent() {
        CharityEvent selected = table.getSelectionModel().getSelectedItem();
        if (selected == null || !confirm("Cancel " + selected.getTitle() + "?",
                "Everyone registered will be told the event is cancelled.")) {
            return;
        }
        try {
            eventFacade.cancelAndNotify(session.getUser(), selected.getId());
            reloadAndSelect(selected.getId());
            Controls.ok(message, "Event cancelled. Everyone registered has been told.");
        } catch (IllegalArgumentException | IllegalStateException | SecurityException e) {
            Controls.error(message, e);
        }
    }

    @FXML
    private void sendReminders() {
        CharityEvent selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        try {
            int sent = eventFacade.sendReminders(session.getUser(), selected.getId());
            Controls.ok(message, sent == 1 ? "1 reminder sent." : sent + " reminders sent.");
        } catch (IllegalArgumentException | IllegalStateException | SecurityException e) {
            Controls.error(message, e);
        }
    }

    // the form's fields as an event; the service checks the rules
    private CharityEvent readForm() {
        CharityEvent event = new CharityEvent();
        event.setTitle(titleField.getText().trim());
        event.setType(typeBox.getValue());
        if (datePicker.getValue() != null) {
            event.setStartsAt(LocalDateTime.of(datePicker.getValue(), readTime()));
        }
        event.setLocation(locationField.getText().trim());
        event.setCapacity(readCapacity());
        event.setDescription(descriptionArea.getText().trim());
        return event;
    }

    private LocalTime readTime() {
        String text = timeField.getText().trim();
        if (text.isEmpty()) {
            throw new IllegalArgumentException("Start time is required");
        }
        try {
            return LocalTime.parse(text, Formats.TIME);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Time must look like 18:00");
        }
    }

    private int readCapacity() {
        String text = capacityField.getText().trim();
        if (text.isEmpty()) {
            return 0;
        }
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Capacity must be a whole number");
        }
    }

    private void reloadAndSelect(long eventId) {
        table.getItems().setAll(events.getAll());
        countLabel.setText(table.getItems().size() + " events");
        table.getItems().stream().filter(event -> event.getId() == eventId).findFirst()
                .ifPresent(event -> table.getSelectionModel().select(event));
    }

    private boolean confirm(String question, String detail) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, detail, ButtonType.YES, ButtonType.NO);
        alert.setHeaderText(question);
        if (table.getScene() != null) {
            alert.initOwner(table.getScene().getWindow());
            alert.getDialogPane().getStylesheets().setAll(table.getScene().getStylesheets());
        }
        return alert.showAndWait().filter(ButtonType.YES::equals).isPresent();
    }
}
