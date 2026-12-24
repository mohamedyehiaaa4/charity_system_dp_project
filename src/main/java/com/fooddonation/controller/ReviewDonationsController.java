package com.fooddonation.controller;

import com.fooddonation.document.DonationReceiptDocument;
import com.fooddonation.command.ApproveDonationCommand;
import com.fooddonation.command.Command;
import com.fooddonation.command.CommandInvoker;
import com.fooddonation.command.CommandRecord;
import com.fooddonation.command.MarkDeliveredCommand;
import com.fooddonation.command.MarkPickedUpCommand;
import com.fooddonation.command.RejectDonationCommand;
import com.fooddonation.model.donation.Donation;
import com.fooddonation.model.donation.DonationType;
import com.fooddonation.model.donation.state.DonationAction;
import com.fooddonation.model.donation.state.DonationStates;
import com.fooddonation.model.lookup.DonationStatus;
import com.fooddonation.service.DonationOperations;
import com.fooddonation.service.PaymentService;
import com.fooddonation.service.ReceiptService;
import com.fooddonation.view.Controls;
import com.fooddonation.view.Formats;
import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.LongFunction;

/** DON-5 and DON-6: the coordinator reviews donations and moves them through the lifecycle. */
public class ReviewDonationsController implements Refreshable {
    private static final String ALL = "All statuses";
    private static final int HIGH_PRIORITY = 10;
    private static final int HISTORY_SHOWN = 20;
    private static final PseudoClass URGENT = PseudoClass.getPseudoClass("urgent");

    private final DonationOperations donations;
    private final ReceiptService receipts;
    private final PaymentService payments;
    private final CommandInvoker commands;
    private final Session session;

    @FXML private Label waitingValue;
    @FXML private Label approvedValue;
    @FXML private Label pickedUpValue;
    @FXML private Label expiringValue;
    @FXML private Label moneyValue;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> statusFilter;
    @FXML private TableView<Donation> table;
    @FXML private TableColumn<Donation, String> idColumn;
    @FXML private TableColumn<Donation, String> donorColumn;
    @FXML private TableColumn<Donation, String> whatColumn;
    @FXML private TableColumn<Donation, String> extrasColumn;
    @FXML private TableColumn<Donation, String> priorityColumn;
    @FXML private TableColumn<Donation, String> statusColumn;
    @FXML private TableColumn<Donation, String> expiryColumn;
    @FXML private TableColumn<Donation, String> pickupColumn;
    @FXML private Button approveButton;
    @FXML private Button rejectButton;
    @FXML private Button pickedUpButton;
    @FXML private Button deliveredButton;
    @FXML private Button receiptButton;
    @FXML private TableView<CommandRecord> historyTable;
    @FXML private TableColumn<CommandRecord, String> historyTimeColumn;
    @FXML private TableColumn<CommandRecord, String> historyUserColumn;
    @FXML private TableColumn<CommandRecord, String> historyActionColumn;
    @FXML private Label message;

    public ReviewDonationsController(DonationOperations donations, ReceiptService receipts, PaymentService payments,
                                     CommandInvoker commands, Session session) {
        this.donations = donations;
        this.receipts = receipts;
        this.payments = payments;
        this.commands = commands;
        this.session = session;
    }

    @FXML
    private void initialize() {
        statusFilter.getItems().setAll(ALL, DonationStatus.SUBMITTED, DonationStatus.APPROVED,
                DonationStatus.REJECTED, DonationStatus.PICKED_UP, DonationStatus.DELIVERED);
        statusFilter.setValue(ALL);
        statusFilter.valueProperty().addListener((obs, old, value) -> refresh());
        searchField.textProperty().addListener((obs, old, value) -> refresh());

        Controls.column(idColumn, d -> "#" + d.getId());
        Controls.column(donorColumn, d -> d.getDonor().getName());
        Controls.column(whatColumn, Formats::what);
        // the Decorator's add-ons as small tags
        Controls.nodeColumn(extrasColumn, d -> Controls.tags(Formats.addOns(d)));
        Controls.nodeColumn(priorityColumn, d -> d.getPriority() >= HIGH_PRIORITY
                ? Controls.styled(String.valueOf(d.getPriority()), "priority", "high")
                : Controls.styled(String.valueOf(d.getPriority()), "priority"));
        Controls.nodeColumn(statusColumn, d -> Controls.styled(Formats.status(d), "badge", Formats.statusStyle(d)));
        Controls.nodeColumn(expiryColumn, d -> Formats.nearExpiry(d, LocalDate.now())
                ? Controls.styled(Formats.date(d.getExpiry()), "soon")
                : Controls.styled(d.getExpiry() == null ? "—" : Formats.date(d.getExpiry())));
        Controls.column(pickupColumn, Formats::pickup);

        // a red edge on rows that need attention first
        table.setRowFactory(view -> new TableRow<>() {
            @Override
            protected void updateItem(Donation item, boolean empty) {
                super.updateItem(item, empty);
                pseudoClassStateChanged(URGENT, !empty && item != null && isUrgent(item));
            }
        });
        table.setPlaceholder(new Label("No donations match."));

        Controls.column(historyTimeColumn, r -> Formats.dateTime(r.getExecutedAt()));
        Controls.column(historyUserColumn, CommandRecord::getUserName);
        Controls.column(historyActionColumn, CommandRecord::getDescription);
        historyTable.setPlaceholder(new Label("No actions yet."));
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> updateButtons(selected));
        updateButtons(null);
    }

    /** Highest priority first, so urgent donations are at the top. */
    @Override
    public void refresh() {
        Donation selected = table.getSelectionModel().getSelectedItem();
        List<Donation> all = donations.getAllDonations(session.getUser());
        updateCards(all);
        String search = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase(Locale.ROOT);
        List<Donation> shown = all.stream()
                .filter(d -> ALL.equals(statusFilter.getValue()) || Formats.status(d).equals(statusFilter.getValue()))
                .filter(d -> search.isEmpty() || (d.getDonor().getName() + " " + Formats.what(d))
                        .toLowerCase(Locale.ROOT).contains(search))
                .sorted(Comparator.comparingInt(Donation::getPriority).reversed().thenComparing(Donation::getId))
                .toList();
        table.getItems().setAll(shown);
        if (selected != null) {
            shown.stream().filter(d -> d.getId() == selected.getId()).findFirst()
                    .ifPresent(d -> table.getSelectionModel().select(d));
        }
        updateButtons(table.getSelectionModel().getSelectedItem());
        // the invoker's log, newest first
        historyTable.getItems().setAll(commands.history().stream().limit(HISTORY_SHOWN).toList());
    }

    /** Donations waiting for review, shown next to "Donations" in the sidebar. */
    @Override
    public String badge() {
        long waiting = count(donations.getAllDonations(session.getUser()), DonationStatus.SUBMITTED);
        return waiting == 0 ? "" : String.valueOf(waiting);
    }

    private void updateCards(List<Donation> all) {
        LocalDate today = LocalDate.now();
        waitingValue.setText(String.valueOf(count(all, DonationStatus.SUBMITTED)));
        approvedValue.setText(String.valueOf(count(all, DonationStatus.APPROVED)));
        pickedUpValue.setText(String.valueOf(count(all, DonationStatus.PICKED_UP)));
        expiringValue.setText(String.valueOf(all.stream().filter(d -> Formats.nearExpiry(d, today)).count()));
        moneyValue.setText(payments.totalReceived().stripTrailingZeros().toPlainString());
    }

    private static long count(List<Donation> all, String status) {
        return all.stream().filter(d -> status.equals(Formats.status(d))).count();
    }

    private static boolean isUrgent(Donation donation) {
        String status = Formats.status(donation);
        boolean active = !DonationStatus.REJECTED.equals(status) && !DonationStatus.DELIVERED.equals(status);
        return active && (donation.getPriority() >= HIGH_PRIORITY || Formats.nearExpiry(donation, LocalDate.now()));
    }

    @FXML
    private void approve() {
        change(id -> new ApproveDonationCommand(donations, session.getUser(), id), "approved");
    }

    @FXML
    private void reject() {
        Controls.ask(table, "Reject donation", "Why is this donation rejected?", "Reason the donor will see")
                .ifPresent(reason -> change(id -> new RejectDonationCommand(donations, session.getUser(), id, reason), "rejected"));
    }

    @FXML
    private void markPickedUp() {
        change(id -> new MarkPickedUpCommand(donations, session.getUser(), id), "marked as picked up");
    }

    @FXML
    private void markDelivered() {
        change(id -> new MarkDeliveredCommand(donations, session.getUser(), id), "marked as delivered");
    }

    @FXML
    private void showReceipt() {
        try {
            long id = selectedId();
            Controls.showDocument(table, "Receipt for donation #" + id,
                    new DonationReceiptDocument(receipts.getReceipt(session.getUser(), id)).generate());
            Controls.clear(message);
        } catch (IllegalStateException | IllegalArgumentException e) {
            Controls.error(message, e);
        }
    }

    /** DON-6: runs the same check the scheduler runs every minute. */
    @FXML
    private void checkExpiry() {
        List<Donation> warned = donations.checkExpiringDonations(session.getUser());
        Controls.ok(message, warned.isEmpty()
                ? "No new donations near expiry."
                : warned.size() + " donation(s) near expiry. The coordinator inbox has the warnings.");
        refresh();
    }

    /** Every action runs as a Command, so the invoker logs who did what. */
    private void change(LongFunction<Command> command, String done) {
        try {
            long id = selectedId();
            commands.run(session.getUser(), command.apply(id));
            Controls.ok(message, "Donation #" + id + " " + done + ". The donor has been notified.");
            refresh();
        } catch (IllegalArgumentException | IllegalStateException | SecurityException e) {
            Controls.error(message, e);
        }
    }

    private long selectedId() {
        Donation selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            throw new IllegalArgumentException("Select a donation first");
        }
        return selected.getId();
    }

    /** Only the moves the selected donation's state allows are enabled (State pattern). */
    private void updateButtons(Donation selected) {
        Set<DonationAction> allowed = selected == null
                ? Set.of()
                : DonationStates.forStatus(selected.getStatus().getName()).allowedActions();
        approveButton.setDisable(!allowed.contains(DonationAction.APPROVE));
        rejectButton.setDisable(!allowed.contains(DonationAction.REJECT));
        boolean money = selected != null && selected.getType() == DonationType.MONEY;
        pickedUpButton.setDisable(money || !allowed.contains(DonationAction.PICK_UP));
        deliveredButton.setDisable(money || !allowed.contains(DonationAction.DELIVER));
        receiptButton.setDisable(selected == null || !ReceiptService.isAccepted(selected));
    }
}
