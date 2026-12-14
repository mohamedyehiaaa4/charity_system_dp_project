package com.fooddonation.facade;

import com.fooddonation.model.donation.Donation;
import com.fooddonation.model.donation.DonationRequest;
import com.fooddonation.model.donation.addon.AddOn;
import com.fooddonation.model.payment.Payment;
import com.fooddonation.model.payment.PaymentDetails;
import com.fooddonation.model.user.User;
import com.fooddonation.service.DonationOperations;
import com.fooddonation.service.PaymentService;
import com.fooddonation.service.ReceiptService;
import java.math.BigDecimal;
import java.util.Set;

/** Facade pattern. One call for the controllers instead of donations + payments + receipts + notifications. (owner: Mark) */
public class DonationFacade {
    private final DonationOperations donations;
    private final PaymentService payments;
    private final ReceiptService receipts;

    public DonationFacade(DonationOperations donations, PaymentService payments, ReceiptService receipts) {
        this.donations = donations;
        this.payments = payments;
        this.receipts = receipts;
    }

    /** Creates the money donation and pays it. A failed payment leaves no paid donation behind. */
    public Payment donateMoney(User caller, BigDecimal amount, PaymentDetails details) {
        throw new UnsupportedOperationException("TODO Phase 2 (Mark)");
    }

    public Donation donateFood(User caller, DonationRequest request, Set<AddOn> addOns) {
        throw new UnsupportedOperationException("TODO Phase 2 (Mark)");
    }
}
