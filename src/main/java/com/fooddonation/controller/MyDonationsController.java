package com.fooddonation.controller;

import com.fooddonation.document.AnnualTaxSummaryDocument;
import com.fooddonation.document.DonationReceiptDocument;
import com.fooddonation.model.donation.Donation;
import com.fooddonation.model.donation.FoodDonation;
import com.fooddonation.model.donation.MoneyDonation;
import com.fooddonation.model.lookup.DonationStatus;
import com.fooddonation.service.DonationOperations;
import com.fooddonation.service.ReceiptService;
import com.fooddonation.service.PaymentService;
import com.fooddonation.model.payment.PaymentMethod;
import com.fooddonation.view.Controls;
import com.fooddonation.view.Formats;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.time.Year;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/** DON-8 and DON-10: the donor's own donations with a progress tracker, receipts and the yearly tax summary. */
public class MyDonationsController implements Refreshable {
    private static final List<String> FOOD_STEPS = List.of(DonationStatus.SUBMITTED, DonationStatus.APPROVED,
            DonationStatus.PICKED_UP, DonationStatus.DELIVERED);

    private static final List<String> MONEY_STEPS = List.of(DonationStatus.SUBMITTED, DonationStatus.APPROVED);

    private final DonationOperations donations;
    private final ReceiptService receipts;
    private final PaymentService payments;
    private final Session session;

    @FXML private Label totalValue;
    @FXML private Label foodValue;
    @FXML private Label moneyValue;
    @FXML private Label progressValue;
    @FXML private VBox foodList;
    @FXML private VBox moneyList;
    @FXML private Spinner<Integer> yearSpinner;
    @FXML private Label message;

    public MyDonationsController(DonationOperations donations, ReceiptService receipts, PaymentService payments, Session session) {
        this.donations = donations;
        this.receipts = receipts;
        this.payments = payments;
        this.session = session;
    }

    @FXML
    private void initialize() {
        int year = Year.now().getValue();
        yearSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(2000, year + 1, year));
    }

    /** Newest first. */
    @Override
    public void refresh() {
        List<Donation> mine = donations.getMyDonations(session.getUser()).stream()
                .sorted(Comparator.comparing(Donation::getId).reversed())
                .toList();
        totalValue.setText(String.valueOf(mine.size()));
        foodValue.setText(String.valueOf(mine.stream().filter(d -> d.getBaseDonation() instanceof FoodDonation).count()));
        BigDecimal money = mine.stream()
                .filter(d -> !DonationStatus.REJECTED.equals(Formats.status(d)))
                .map(Donation::getBaseDonation)
                .filter(d -> d instanceof MoneyDonation m && m.getAmount() != null)
                .map(d -> ((MoneyDonation) d).getAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        moneyValue.setText(money.stripTrailingZeros().toPlainString());
        progressValue.setText(String.valueOf(mine.stream().filter(d -> {
            String status = Formats.status(d);
            if (d.getBaseDonation() instanceof MoneyDonation) {
                return DonationStatus.SUBMITTED.equals(status);
            }
            return !DonationStatus.DELIVERED.equals(status) && !DonationStatus.REJECTED.equals(status);
        }).count()));

        Map<Long, PaymentMethod> methods = payments.getMyPaymentMethods(session.getUser());
        foodList.getChildren().clear();
        moneyList.getChildren().clear();
        for (Donation donation : mine) {
            VBox target = donation.getBaseDonation() instanceof MoneyDonation ? moneyList : foodList;
            target.getChildren().add(card(donation, methods.get(donation.getId())));
        }
        if (foodList.getChildren().isEmpty()) {
            foodList.getChildren().add(Controls.styled("No food donations yet.", "muted"));
        }
        if (moneyList.getChildren().isEmpty()) {
            moneyList.getChildren().add(Controls.styled("No money donations yet.", "muted"));
        }
    }

    /** One donation: what it is on the left, where it is in the lifecycle in the middle, receipt on the right. */
    private Node card(Donation donation, PaymentMethod method) {
        HBox tags = Controls.tags(Formats.addOns(donation));
        HBox heading = new HBox(8);
        heading.setAlignment(Pos.CENTER_LEFT);
        if (method != null) {
            heading.getChildren().add(Controls.styled(method.getLabel(), "badge", "r-donor"));
        }
        heading.getChildren().add(Controls.styled(Formats.what(donation), "donation-title"));
        VBox info = new VBox(3, heading,
                Controls.styled("#" + donation.getId() + " · " + Formats.label(donation.getType())
                        + " · Priority " + donation.getPriority(), "meta"), tags);
        info.setPrefWidth(270);
        info.setMinWidth(220);

        Node middle;
        if (DonationStatus.REJECTED.equals(Formats.status(donation))) {
            String reason = donation.getRejectionReason() == null ? "" : donation.getRejectionReason();
            middle = new VBox(3, Controls.styled("✕ Rejected", "rejected-text"),
                    Controls.styled("Reason: " + reason, "meta"));
        } else {
            middle = tracker(donation);
        }
        HBox.setHgrow(middle, Priority.ALWAYS);

        Button receipt = new Button("Receipt");
        receipt.getStyleClass().add("small");
        receipt.setDisable(!ReceiptService.isAccepted(donation));
        receipt.setOnAction(e -> showReceipt(receipt, donation));
        VBox right = new VBox(6, Controls.styled("Submitted " + Formats.dateTime(donation.getCreatedAt()), "meta"),
                receipt);
        right.setAlignment(Pos.CENTER_RIGHT);
        right.setMinWidth(160);

        HBox card = new HBox(info, middle, right);
        card.getStyleClass().add("donation-card");
        return card;
    }

    /** Money ends at approval. Food continues through pickup and delivery. */
    private Node tracker(Donation donation) {
        boolean money = donation.getBaseDonation() instanceof MoneyDonation;
        List<String> steps = money ? MONEY_STEPS : FOOD_STEPS;
        String status = Formats.status(donation);
        int reached = money && ReceiptService.isAccepted(donation) ? 1 : Math.max(0, steps.indexOf(status));
        HBox track = new HBox();
        track.setAlignment(Pos.TOP_CENTER);
        for (int i = 0; i < steps.size(); i++) {
            if (i > 0) {
                Region line = new Region();
                line.getStyleClass().add("step-line");
                if (i <= reached) {
                    line.getStyleClass().add("done");
                }
                HBox.setHgrow(line, Priority.ALWAYS);
                line.setTranslateY(7);
                line.setMinWidth(30);
                track.getChildren().add(line);
            }
            String state = i <= reached ? "done" : i == reached + 1 ? "next" : "";
            Region dot = new Region();
            dot.getStyleClass().add("step-dot");
            Label name = Controls.styled(i == reached + 1 && i == 1 ? "Waiting for review" : steps.get(i), "step-label");
            if (!state.isEmpty()) {
                dot.getStyleClass().add(state);
                name.getStyleClass().add(state);
            }
            VBox step = new VBox(5, dot, name);
            step.setAlignment(Pos.TOP_CENTER);
            step.setMinWidth(90);
            track.getChildren().add(step);
        }
        return track;
    }

    private void showReceipt(Node owner, Donation donation) {
        try {
            Controls.showDocument(owner, "Receipt for donation #" + donation.getId(),
                    new DonationReceiptDocument(receipts.getReceipt(session.getUser(), donation.getId())).generate());
            Controls.clear(message);
        } catch (IllegalStateException | IllegalArgumentException | SecurityException e) {
            Controls.error(message, e);
        }
    }

    @FXML
    private void showAnnualSummary() {
        try {
            int year = yearSpinner.getValue();
            Controls.showDocument(yearSpinner, "Donation summary " + year, new AnnualTaxSummaryDocument(
                    receipts.getAnnualSummary(session.getUser(), session.getUser().getId(), year)).generate());
            Controls.clear(message);
        } catch (IllegalStateException | SecurityException e) {
            Controls.error(message, e);
        }
    }
}
