package com.fooddonation.service;

import com.fooddonation.model.donation.Donation;
import com.fooddonation.model.donation.DonationRequest;
import com.fooddonation.model.donation.addon.AddOn;
import com.fooddonation.model.user.User;

import java.util.List;
import java.util.Set;

/**
 * Everything the screens can do with donations. DonationService is the real subject and
 * DonationServiceProxy the protection proxy (Proxy pattern). Changing this interface affects
 * Ashry (State), Jana (Proxy), Ezz (Command) and Mark (Facade): agree it with them first.
 */
public interface DonationOperations {

    Donation submitDonation(User caller, DonationRequest request, Set<AddOn> addOns);

    List<Donation> getMyDonations(User caller);

    List<Donation> getAllDonations(User caller);

    void approve(User caller, long id);

    void reject(User caller, long id, String reason);

    void markPickedUp(User caller, long id);

    void markDelivered(User caller, long id);

    /** DON-6: runs the near-expiry check now and returns the donations newly warned about. */
    List<Donation> checkExpiringDonations(User caller);
}
