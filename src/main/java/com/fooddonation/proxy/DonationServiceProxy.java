package com.fooddonation.proxy;

import com.fooddonation.model.donation.Donation;
import com.fooddonation.model.donation.DonationRequest;
import com.fooddonation.model.donation.addon.AddOn;
import com.fooddonation.model.user.User;
import com.fooddonation.service.DonationOperations;
import com.fooddonation.model.user.Role;

import java.util.List;
import java.util.Set;

/**
 * Proxy pattern, protection proxy (owner: Jana). Checks the caller's role, then passes the call on.
 * Every call checks that the caller is signed in, active and has the right role, then passes the
 * call on to the real DonationService, which does no role checks of its own.
 */
public class DonationServiceProxy implements DonationOperations {
    private final DonationOperations real;

    public DonationServiceProxy(DonationOperations real) {
        this.real = real;
    }

    @Override
    public Donation submitDonation(User caller, DonationRequest request, Set<AddOn> addOns) {
        requireRole(caller, Role.DONOR);
        return real.submitDonation(caller, request, addOns);
    }

    @Override
    public List<Donation> getMyDonations(User caller) {
        requireRole(caller, Role.DONOR);
        return real.getMyDonations(caller);
    }

    @Override
    public List<Donation> getAllDonations(User caller) {
        requireRole(caller, Role.COORDINATOR);
        return real.getAllDonations(caller);
    }

    @Override
    public void approve(User caller, long id) {
        requireRole(caller, Role.COORDINATOR);
        real.approve(caller, id);
    }

    @Override
    public void reject(User caller, long id, String reason) {
        requireRole(caller, Role.COORDINATOR);
        real.reject(caller, id, reason);
    }

    @Override
    public void markPickedUp(User caller, long id) {
        requireRole(caller, Role.COORDINATOR);
        real.markPickedUp(caller, id);
    }

    @Override
    public void markDelivered(User caller, long id) {
        requireRole(caller, Role.COORDINATOR);
        real.markDelivered(caller, id);
    }

    @Override
    public List<Donation> checkExpiringDonations(User caller) {
        requireRole(caller, Role.COORDINATOR);
        return real.checkExpiringDonations(caller);
    }

    //Protection proxy
    private static void requireRole(User caller, Role... allowed) {
        if (caller == null) {
            throw new SecurityException("You must be signed in");
        }
        if (!caller.isActive()) {
            throw new SecurityException("Your account is deactivated");
        }
        for (Role role : allowed) {
            if (caller.getRole() == role) return;
        }

        throw new SecurityException("Not allowed for role " + caller.getRole());
    }
}
