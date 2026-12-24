package com.fooddonation.controller;

import com.fooddonation.model.payment.Payment;
import com.fooddonation.service.PaymentService;
import com.fooddonation.view.Controls;
import com.fooddonation.view.Formats;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.util.Comparator;
import java.util.List;

/** Payments page (PAY-1): every payment for the coordinator, with the total received. */
public class PaymentsController implements Refreshable {
    private final PaymentService payments;
    private final Session session;

    @FXML private Label totalValue;
    @FXML private Label successfulValue;
    @FXML private Label failedValue;
    @FXML private Label message;
    @FXML private TableView<Payment> table;
    @FXML private TableColumn<Payment, String> idColumn;
    @FXML private TableColumn<Payment, String> donationColumn;
    @FXML private TableColumn<Payment, String> methodColumn;
    @FXML private TableColumn<Payment, String> amountColumn;
    @FXML private TableColumn<Payment, String> referenceColumn;
    @FXML private TableColumn<Payment, String> dateColumn;
    @FXML private TableColumn<Payment, String> resultColumn;

    public PaymentsController(PaymentService payments, Session session) {
        this.payments = payments;
        this.session = session;
    }

    /** Runs once when the page is loaded: tells each column what to show from a Payment. */
    @FXML
    private void initialize() {
        Controls.column(idColumn, p -> String.valueOf(p.getId()));
        Controls.column(donationColumn, p -> "#" + p.getDonationId());
                Controls.column(methodColumn, p -> switch (p.getMethod()) {
            case ONLINE -> "Card";
            case CHECK -> "Check";
        });
        Controls.column(amountColumn, p -> p.getAmount().toPlainString());
        Controls.column(referenceColumn, p -> p.getReference() == null ? "—" : p.getReference());
        Controls.column(dateColumn, p -> Formats.dateTime(p.getPaidAt()));
        Controls.nodeColumn(resultColumn, p -> p.isSuccessful()
                ? Controls.styled("Paid", "badge", "s-delivered")
                : Controls.styled("Declined", "badge", "s-rejected"));
    }

    /** Runs every time the coordinator opens the tab. Newest payments first. */
    @Override
    public void refresh() {
        try {
            List<Payment> all = payments.getAllPayments(session.getUser()).stream()
                    .sorted(Comparator.comparing(Payment::getId).reversed())
                    .toList();
            long successful = all.stream().filter(Payment::isSuccessful).count();

            totalValue.setText(payments.totalReceived().toPlainString());
            successfulValue.setText(String.valueOf(successful));
            failedValue.setText(String.valueOf(all.size() - successful));
            table.setItems(FXCollections.observableArrayList(all));
            Controls.clear(message);
        } catch (SecurityException e) {
            Controls.error(message, e);
        }
    }
}
