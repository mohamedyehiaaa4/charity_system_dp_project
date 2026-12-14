package com.fooddonation.proxy;

import com.fooddonation.model.donation.Donation;
import com.fooddonation.model.donation.DonationRequest;
import com.fooddonation.model.donation.addon.AddOn;
import com.fooddonation.model.user.User;
import com.fooddonation.service.DonationOperations;

import java.util.List;
import java.util.Set;

/**
 * Proxy pattern, protection proxy (owner: Jana). Checks the caller's role, then passes the call on.
 * For now every method only passes the call on, so the app keeps working; the role checks move here
 * from DonationService.
 */
public class DonationServiceProxy implements DonationOperations {
    private final DonationOperations real;

    public DonationServiceProxy(DonationOperations real) {
        this.real = real;
    }

    @Override
    public Donation submitDonation(User caller, DonationRequest request, Set<AddOn> addOns) {
        return real.submitDonation(caller, request, addOns);
    }

    @Override
    public List<Donation> getMyDonations(User caller) {
        return real.getMyDonations(caller);
    }

    @Override
    public List<Donation> getAllDonations(User caller) {
        return real.getAllDonations(caller);
    }

    @Override
    public void approve(User caller, long id) {
        real.approve(caller, id);
    }

    @Override
    public void reject(User caller, long id, String reason) {
        real.reject(caller, id, reason);
    }

    @Override
    public void markPickedUp(User caller, long id) {
        real.markPickedUp(caller, id);
    }

    @Override
    public void markDelivered(User caller, long id) {
        real.markDelivered(caller, id);
    }
}
