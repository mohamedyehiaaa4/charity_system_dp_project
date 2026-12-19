package com.fooddonation.controller;

import com.fooddonation.command.AddLookupCommand;
import com.fooddonation.command.Command;
import com.fooddonation.command.CommandInvoker;
import com.fooddonation.command.DeleteLookupCommand;
import com.fooddonation.command.RenameLookupCommand;
import com.fooddonation.model.lookup.LookupEntry;
import com.fooddonation.model.lookup.LookupType;
import com.fooddonation.service.LookupService;
import com.fooddonation.view.Controls;
import com.fooddonation.view.Formats;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/**
 * DON-7: create, read, update and delete food categories and storage types.
 * Donation statuses are not shown: the five lifecycle statuses are fixed (protected system rows).
 */
public class LookupTablesController implements Refreshable {
    private final LookupService lookups;
    private final CommandInvoker commands;
    private final Session session;

    @FXML private ComboBox<LookupType> typeBox;
    @FXML private TableView<LookupEntry> table;
    @FXML private TableColumn<LookupEntry, String> nameColumn;
    @FXML private TextField nameField;
    @FXML private Button renameButton;
    @FXML private Button deleteButton;
    @FXML private Button undoButton;
    @FXML private Label undoDescription;
    @FXML private Label message;

    public LookupTablesController(LookupService lookups, CommandInvoker commands, Session session) {
        this.lookups = lookups;
        this.commands = commands;
        this.session = session;
    }

    @FXML
    private void initialize() {
        typeBox.getItems().setAll(LookupType.FOOD_CATEGORY, LookupType.STORAGE_TYPE);
        typeBox.setValue(LookupType.FOOD_CATEGORY);
        Controls.showAs(typeBox, Formats::label);
        typeBox.valueProperty().addListener((obs, old, type) -> refresh());

        Controls.column(nameColumn, LookupEntry::getName);
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            nameField.setText(selected == null ? "" : selected.getName());
            boolean editable = selected != null && !selected.isSystem();
            renameButton.setDisable(!editable);
            deleteButton.setDisable(!editable);
        });
        renameButton.setDisable(true);
        deleteButton.setDisable(true);
    }

    @Override
    public void refresh() {
        table.getSelectionModel().clearSelection();
        nameField.clear();
        table.getItems().setAll(lookups.getAll(typeBox.getValue()));
        updateUndo();
    }

    private void updateUndo() {
        undoButton.setDisable(!commands.canUndo());
        undoDescription.setText(commands.undoDescription());
    }

    @FXML
    private void add() {
        String name = nameField.getText().trim();
        run(new AddLookupCommand(lookups, session.getUser(), typeBox.getValue(), name), name);
    }

    @FXML
    private void rename() {
        LookupEntry selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        String name = nameField.getText().trim();
        run(new RenameLookupCommand(lookups, session.getUser(), typeBox.getValue(), selected.getId(), name), name);
    }

    @FXML
    private void delete() {
        LookupEntry selected = table.getSelectionModel().getSelectedItem();
        if (selected != null) {
            run(new DeleteLookupCommand(lookups, session.getUser(), typeBox.getValue(), selected.getId()), null);
        }
    }

    private void run(Command command, String selectName) {
        try {
            commands.run(session.getUser(), command);
            refresh();
            table.getItems().stream().filter(entry -> entry.getName().equals(selectName))
                    .findFirst().ifPresent(entry -> {
                        table.getSelectionModel().select(entry);
                        table.scrollTo(entry);
                    });
            Controls.ok(message, command.description());
        } catch (IllegalArgumentException | IllegalStateException | SecurityException e) {
            updateUndo();
            Controls.error(message, e);
        }
    }

    @FXML
    private void undo() {
        try {
            String action = commands.undoDescription();
            commands.undoLast(session.getUser());
            refresh();
            Controls.ok(message, "Undid: " + action);
        } catch (IllegalArgumentException | IllegalStateException | SecurityException e) {
            updateUndo();
            Controls.error(message, e);
        }
    }
}
