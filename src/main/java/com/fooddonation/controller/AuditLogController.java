package com.fooddonation.controller;

import com.fooddonation.command.CommandInvoker;
import com.fooddonation.command.CommandRecord;
import com.fooddonation.view.Controls;
import com.fooddonation.view.Formats;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Audit log page: the command history kept by Ezz's CommandInvoker (Command pattern). */
public class AuditLogController implements Refreshable {
    private final CommandInvoker commands;
    private final Session session;

    @FXML private Label totalValue;
    @FXML private Label todayValue;
    @FXML private Label peopleValue;
    @FXML private TextField searchField;
    @FXML private Label countLabel;
    @FXML private TableView<CommandRecord> table;
    @FXML private TableColumn<CommandRecord, String> whenColumn;
    @FXML private TableColumn<CommandRecord, String> whoColumn;
    @FXML private TableColumn<CommandRecord, String> whatColumn;

    public AuditLogController(CommandInvoker commands, Session session) {
        this.commands = commands;
        this.session = session;
    }

    @FXML
    private void initialize() {
        Controls.nodeColumn(whenColumn, r -> Controls.styled(Formats.dateTime(r.getExecutedAt()), "muted"));
        Controls.nodeColumn(whoColumn, r -> Controls.styled(r.getUserName(), "field-label"));
        Controls.column(whatColumn, CommandRecord::getDescription);
        table.setPlaceholder(new Label("No actions recorded yet. Coordinator actions such as approving a "
                + "donation or editing a lookup table show up here."));
        searchField.textProperty().addListener((obs, old, text) -> refresh());
    }

    @FXML
    @Override
    public void refresh() {
        List<CommandRecord> all = commands.history().stream()
                .sorted(Comparator.comparing(CommandRecord::getExecutedAt).reversed())
                .toList();
        LocalDate today = LocalDate.now();
        totalValue.setText(String.valueOf(all.size()));
        todayValue.setText(String.valueOf(all.stream()
                .filter(r -> r.getExecutedAt().toLocalDate().equals(today)).count()));
        peopleValue.setText(String.valueOf(all.stream().map(CommandRecord::getUserName).distinct().count()));

        String search = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase(Locale.ROOT);
        List<CommandRecord> shown = all.stream()
                .filter(r -> search.isEmpty()
                        || (r.getUserName() + " " + r.getDescription()).toLowerCase(Locale.ROOT).contains(search))
                .toList();
        table.getItems().setAll(shown);
        countLabel.setText(shown.size() == all.size() ? "" : shown.size() + " of " + all.size() + " shown");
    }
}
