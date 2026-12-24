package com.fooddonation.facade;

import com.fooddonation.model.donation.Donation;
import com.fooddonation.model.donation.DonationRequest;
import com.fooddonation.model.donation.DonationType;
import com.fooddonation.model.donation.MoneyDonation;
import com.fooddonation.model.donation.addon.AddOn;
import com.fooddonation.model.lookup.DonationStatus;
import com.fooddonation.model.payment.Payment;
import com.fooddonation.model.payment.PaymentDetails;
import com.fooddonation.model.user.Donor;
import com.fooddonation.model.user.User;
import com.fooddonation.service.DonationOperations;
import com.fooddonation.service.PaymentService;
import com.fooddonation.service.ReceiptService;
import java.math.BigDecimal;
import java.util.Set;

/**
 * Facade pattern. One call for the controllers instead of donations + payments + receipts + notifications.
 * It only puts the calls in the right order; the rules stay in the services behind it. (owner: Mark)
 */
public class DonationFacade {
    private final DonationOperations donations;
    private final PaymentService payments;
    // The receipt can only be built once the coordinator accepts the donation; ReceiptObserver sends it then.
    private final ReceiptService receipts;

    public DonationFacade(DonationOperations donations, PaymentService payments, ReceiptService receipts) {
        this.donations = donations;
        this.payments = payments;
        this.receipts = receipts;
    }

    /**
     * Creates the money donation and pays it. A failed payment leaves no paid donation behind:
     * the donation stays submitted with an unsuccessful payment row, and the coordinator sees the
     * decline on the Payments screen. The donor gets the receipt when the coordinator accepts it.
     *
     * @return the payment, successful or not
     */
    public Payment donateMoney(User caller, BigDecimal amount, PaymentDetails details) {
        if (!(caller instanceof Donor donor)) {
            throw new SecurityException("Only donors can donate money");
        }
        DonationRequest request = new DonationRequest();
        request.setType(DonationType.MONEY);
        request.setDonor(donor);
        request.setAmount(amount);

        Donation donation = donations.submitDonation(caller, request, Set.of());
        return payments.pay(caller, (MoneyDonation) donation.getBaseDonation(), details);
    }

    /** Retries payment for the donor's existing submitted money donation. */
    public Payment retryMoneyPayment(User caller, long donationId, BigDecimal amount, PaymentDetails details) {
        MoneyDonation donation = donations.getMyDonations(caller).stream()
                .filter(item -> item.getId() == donationId)
                .map(Donation::getBaseDonation)
                .filter(MoneyDonation.class::isInstance)
                .map(MoneyDonation.class::cast)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Money donation not found"));
        if (!DonationStatus.SUBMITTED.equals(donation.getStatus().getName())) {
            throw new IllegalStateException("Only submitted donations can be paid");
        }
        if (donation.getAmount().compareTo(amount) != 0) {
            throw new IllegalArgumentException("Keep the original amount to retry this payment");
        }
        return payments.pay(caller, donation, details);
    }

    /** Food needs no payment, so this passes the call on. */
    public Donation donateFood(User caller, DonationRequest request, Set<AddOn> addOns) {
        return donations.submitDonation(caller, request, addOns);
    }
}
