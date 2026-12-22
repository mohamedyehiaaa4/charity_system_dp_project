package com.fooddonation.controller;

import com.fooddonation.document.ImpactReportDocument;
import com.fooddonation.model.beneficiary.Beneficiary;
import com.fooddonation.model.beneficiary.BeneficiaryType;
import com.fooddonation.model.beneficiary.Distribution;
import com.fooddonation.model.donation.Donation;
import com.fooddonation.model.donation.FoodDonation;
import com.fooddonation.model.user.User;
import com.fooddonation.service.BeneficiaryService;
import com.fooddonation.view.Controls;
import com.fooddonation.view.Formats;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Beneficiaries page (BEN-1..4 · Owner: Resha): the list, the details form, giving out food and the impact report. */
public class BeneficiariesController implements Refreshable {
    private final BeneficiaryService beneficiaries;
    private final Session session;
    private final Map<Long, Double> left = new HashMap<>();   // donation id -> quantity not given out yet

    @FXML private Label countLabel;
    @FXML private TableView<Beneficiary> table;
    @FXML private TableColumn<Beneficiary, String> nameColumn;
    @FXML private TableColumn<Beneficiary, String> typeColumn;
    @FXML private TableColumn<Beneficiary, String> sizeColumn;
    @FXML private TableColumn<Beneficiary, String> priorityColumn;
    @FXML private TableColumn<Beneficiary, String> contactColumn;

    @FXML private Label historyTitle;
    @FXML private TableView<Distribution> historyTable;
    @FXML private TableColumn<Distribution, String> dateColumn;
    @FXML private TableColumn<Distribution, String> donationColumn;
    @FXML private TableColumn<Distribution, String> quantityColumn;

    @FXML private DatePicker fromPicker;
    @FXML private DatePicker toPicker;

    @FXML private Label formTitle;
    @FXML private Label formSubtitle;
    @FXML private TextField nameField;
    @FXML private ComboBox<BeneficiaryType> typeBox;
    @FXML private TextField sizeField;
    @FXML private ComboBox<Integer> priorityBox;
    @FXML private TextField addressField;
    @FXML private TextField contactField;
    @FXML private TextField needsField;
    @FXML private Label message;
    @FXML private Button deleteButton;
    @FXML private Button saveButton;

    @FXML private VBox giveSection;
    @FXML private ComboBox<Donation> donationBox;
    @FXML private TextField quantityField;

    public BeneficiariesController(BeneficiaryService beneficiaries, Session session) {
        this.beneficiaries = beneficiaries;
        this.session = session;
    }

    @FXML
    private void initialize() {
        Controls.column(nameColumn, Beneficiary::getName);
        Controls.column(typeColumn, b -> Formats.label(b.getType()));
        Controls.column(sizeColumn, b -> String.valueOf(b.getFamilySize()));
        Controls.nodeColumn(priorityColumn, b -> Controls.styled(priorityText(b.getPriorityLevel()), "badge",
                b.getPriorityLevel() >= 4 ? "s-rejected" : "s-submitted"));
        Controls.column(contactColumn, b -> b.getContact() == null ? "" : b.getContact());

        Controls.column(dateColumn, d -> Formats.date(d.getDistributedOn()));
        Controls.column(donationColumn, d -> "#" + d.getDonation().getId() + " · " + Formats.what(d.getDonation()));
        Controls.column(quantityColumn, d -> amount(d.getQuantity(), d.getDonation()));

        typeBox.getItems().setAll(BeneficiaryType.values());
        Controls.showAs(typeBox, Formats::label);
        priorityBox.getItems().setAll(5, 4, 3, 2, 1);
        Controls.showAs(priorityBox, BeneficiariesController::priorityText);
        Controls.showAs(donationBox, d -> "#" + d.getId() + " · " + Formats.what(d)
                + " · " + amount(left.getOrDefault(d.getId(), 0.0), d) + " left");

        // the banner takes no space until there is something to say
        message.visibleProperty().bind(message.textProperty().isNotEmpty());
        message.managedProperty().bind(message.textProperty().isNotEmpty());

        // the impact report starts on this month
        LocalDate today = LocalDate.now();
        fromPicker.setValue(today.withDayOfMonth(1));
        toPicker.setValue(today);

        table.setPlaceholder(new Label("No beneficiaries yet."));
        historyTable.setPlaceholder(new Label("Nothing given out yet."));
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, b) -> show(b));
        show(null);
    }

    /** Runs every time the coordinator opens the tab. */
    @Override
    public void refresh() {
        Beneficiary selected = table.getSelectionModel().getSelectedItem();
        table.getItems().setAll(beneficiaries.getByPriority());
        int n = table.getItems().size();
        countLabel.setText(n + (n == 1 ? " beneficiary" : " beneficiaries"));
        loadDonations();
        if (selected != null) {
            select(selected.getId());
        }
    }

    @FXML
    private void newBeneficiary() {
        table.getSelectionModel().clearSelection();
        show(null);
        Controls.clear(message);
        nameField.requestFocus();
    }

    /** Puts back what is saved: the selected beneficiary, or an empty form. */
    @FXML
    private void cancel() {
        show(table.getSelectionModel().getSelectedItem());
        Controls.clear(message);
    }

    @FXML
    private void save() {
        Beneficiary selected = table.getSelectionModel().getSelectedItem();
        try {
            Beneficiary b = fromForm(selected == null ? 0 : selected.getId());
            if (selected == null) {
                b = beneficiaries.add(caller(), b);
                refresh();
                select(b.getId());
                Controls.ok(message, "✓ " + b.getName() + " was added.");
            } else {
                beneficiaries.update(caller(), b);
                refresh();
                Controls.ok(message, "✓ Saved the changes to " + b.getName() + ".");
            }
        } catch (IllegalArgumentException | IllegalStateException | SecurityException e) {
            Controls.error(message, e);
        }
    }

    @FXML
    private void delete() {
        Beneficiary selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        try {
            beneficiaries.remove(caller(), selected.getId());
            refresh();
            show(null);
            Controls.ok(message, "✓ " + selected.getName() + " was deleted.");
        } catch (IllegalArgumentException | IllegalStateException | SecurityException e) {
            Controls.error(message, e);
        }
    }

    /** BEN-3: gives part of a delivered donation to the selected beneficiary. */
    @FXML
    private void giveFood() {
        Beneficiary selected = table.getSelectionModel().getSelectedItem();
        Donation donation = donationBox.getValue();
        try {
            if (selected == null) {
                throw new IllegalArgumentException("Choose a beneficiary first");
            }
            if (donation == null) {
                throw new IllegalArgumentException("Choose a delivered donation");
            }
            double quantity = number(quantityField.getText(), "Quantity");
            beneficiaries.recordDistribution(caller(), donation.getId(), selected.getId(), quantity);
            quantityField.clear();
            loadDonations();
            show(selected);
            Controls.ok(message, "✓ Gave " + amount(quantity, donation) + " of donation #" + donation.getId()
                    + " to " + selected.getName() + ".");
        } catch (IllegalArgumentException | IllegalStateException | SecurityException e) {
            Controls.error(message, e);
        }
    }

    /** BEN-4: the impact report, made by the Template Method document. */
    @FXML
    private void showImpactReport() {
        try {
            String text = new ImpactReportDocument(
                    beneficiaries.impactReport(caller(), fromPicker.getValue(), toPicker.getValue())).generate();
            Controls.clear(message);
            Controls.showDocument(table, "Impact report", text);
        } catch (IllegalArgumentException | SecurityException e) {
            Controls.error(message, e);
        }
    }

    // ---------------------------------------------------------------- helpers

    private void show(Beneficiary b) {
        boolean creating = b == null;
        formTitle.setText(creating ? "New beneficiary" : b.getName());
        formSubtitle.setText(creating ? "Fill in the details, then press Add beneficiary."
                : Formats.label(b.getType()) + " · " + b.getFamilySize() + (b.getFamilySize() == 1 ? " person" : " people"));
        saveButton.setText(creating ? "Add beneficiary" : "Save changes");
        nameField.setText(creating ? "" : b.getName());
        typeBox.setValue(creating ? BeneficiaryType.FAMILY : b.getType());
        sizeField.setText(creating ? "1" : String.valueOf(b.getFamilySize()));
        priorityBox.setValue(creating ? 3 : b.getPriorityLevel());
        addressField.setText(creating ? "" : b.getAddress());
        contactField.setText(creating ? "" : b.getContact());
        needsField.setText(creating ? "" : b.getNeeds());
        deleteButton.setVisible(!creating);
        deleteButton.setManaged(!creating);
        giveSection.setVisible(!creating);
        giveSection.setManaged(!creating);

        historyTitle.setText(creating ? "History" : "History · " + b.getName());
        historyTable.getItems().setAll(creating ? List.of() : beneficiaries.getHistory(b.getId()));
    }

    // the delivered food that still has something left, and how much
    private void loadDonations() {
        left.clear();
        List<Donation> donations = beneficiaries.getDistributableDonations();
        donations.forEach(d -> left.put(d.getId(), beneficiaries.remaining(d)));
        donationBox.getItems().setAll(donations);
        donationBox.setValue(donations.isEmpty() ? null : donations.get(0));
    }

    private Beneficiary fromForm(long id) {
        Beneficiary b = new Beneficiary();
        b.setId(id);
        b.setName(nameField.getText());
        b.setType(typeBox.getValue());
        b.setFamilySize(wholeNumber(sizeField.getText(), "People"));
        b.setPriorityLevel(priorityBox.getValue() == null ? 0 : priorityBox.getValue());
        b.setAddress(blankToNull(addressField.getText()));
        b.setContact(blankToNull(contactField.getText()));
        b.setNeeds(blankToNull(needsField.getText()));
        return b;
    }

    private void select(long id) {
        table.getItems().stream().filter(b -> b.getId() == id).findFirst()
                .ifPresent(b -> table.getSelectionModel().select(b));
    }

    private User caller() {
        return session.getUser();
    }

    private static double number(String text, String field) {
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException | NullPointerException e) {
            throw new IllegalArgumentException(field + " must be a number");
        }
    }

    private static int wholeNumber(String text, String field) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException | NullPointerException e) {
            throw new IllegalArgumentException(field + " must be a whole number");
        }
    }

    /** "4 kg" for a food donation. */
    private static String amount(double quantity, Donation donation) {
        String unit = donation.getBaseDonation() instanceof FoodDonation food && food.getUnit() != null
                ? " " + food.getUnit().name().toLowerCase() : "";
        return BigDecimal.valueOf(quantity).stripTrailingZeros().toPlainString() + unit;
    }

    private static String priorityText(int level) {
        return switch (level) {
            case 5 -> "5 · highest";
            case 1 -> "1 · lowest";
            default -> String.valueOf(level);
        };
    }

    private static String blankToNull(String text) {
        return text == null || text.isBlank() ? null : text.trim();
    }
}
