package com.fooddonation.controller;

import com.fooddonation.facade.EventFacade;
import com.fooddonation.model.event.CharityEvent;
import com.fooddonation.model.event.EventRegistration;
import com.fooddonation.service.EventService;
import com.fooddonation.view.Controls;
import com.fooddonation.view.Formats;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

/**
 * Events page for donors and volunteers (EVT-2, owner: Mark). Reads come from EventService;
 * registering goes through EventFacade so the ticket is sent.
 */
public class MyEventsController implements Refreshable {
    private final EventService events;
    private final EventFacade eventFacade;
    private final Session session;

    @FXML private Button registerButton;
    @FXML private TableView<CharityEvent> upcomingTable;
    @FXML private TableColumn<CharityEvent, String> titleColumn;
    @FXML private TableColumn<CharityEvent, String> typeColumn;
    @FXML private TableColumn<CharityEvent, String> whenColumn;
    @FXML private TableColumn<CharityEvent, String> whereColumn;
    @FXML private TableColumn<CharityEvent, String> aboutColumn;
    @FXML private Label message;

    @FXML private TableView<EventRegistration> ticketsTable;
    @FXML private TableColumn<EventRegistration, String> ticketColumn;
    @FXML private TableColumn<EventRegistration, String> eventColumn;
    @FXML private TableColumn<EventRegistration, String> eventWhenColumn;
    @FXML private TableColumn<EventRegistration, String> ticketStatusColumn;

    public MyEventsController(EventService events, EventFacade eventFacade, Session session) {
        this.events = events;
        this.eventFacade = eventFacade;
        this.session = session;
    }

    @FXML
    private void initialize() {
        Controls.column(titleColumn, CharityEvent::getTitle);
        Controls.column(typeColumn, event -> Formats.label(event.getType()));
        Controls.column(whenColumn, event -> Formats.dateTime(event.getStartsAt()));
        Controls.column(whereColumn, event -> event.getLocation() == null ? "" : event.getLocation());
        Controls.column(aboutColumn, event -> event.getDescription() == null ? "" : event.getDescription());
        upcomingTable.setPlaceholder(new Label("No upcoming events right now."));

        Controls.column(ticketColumn, EventRegistration::getTicketNumber);
        Controls.column(eventColumn, registration -> registration.getEvent().getTitle());
        Controls.column(eventWhenColumn, registration -> Formats.dateTime(registration.getEvent().getStartsAt()));
        Controls.nodeColumn(ticketStatusColumn, this::ticketStatus);
        ticketsTable.setPlaceholder(new Label("You haven't registered for any events yet."));

        registerButton.disableProperty().bind(upcomingTable.getSelectionModel().selectedItemProperty().isNull());
    }

    @Override
    public void refresh() {
        Controls.clear(message);
        try {
            upcomingTable.getItems().setAll(events.getUpcoming());
            ticketsTable.getItems().setAll(events.getMyRegistrations(session.getUser()));
        } catch (IllegalStateException | SecurityException e) {
            Controls.error(message, e);
        }
    }

    @FXML
    private void register() {
        CharityEvent selected = upcomingTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        try {
            EventRegistration registration = eventFacade.registerAndSendTicket(session.getUser(), selected.getId());
            ticketsTable.getItems().add(0, registration);
            Controls.ok(message, "You're registered for " + selected.getTitle() + ". Your ticket is "
                    + registration.getTicketNumber() + ", and we've sent it to you.");
        } catch (IllegalArgumentException | IllegalStateException | SecurityException e) {
            Controls.error(message, e);
        }
    }

    private Node ticketStatus(EventRegistration registration) {
        if (registration.getEvent().isCancelled()) {
            return Controls.styled("Cancelled", "badge", "s-rejected");
        }
        if (registration.isAttended()) {
            return Controls.styled("Attended", "badge", "s-delivered");
        }
        return Controls.styled("Registered", "badge", "s-approved");
    }
}
