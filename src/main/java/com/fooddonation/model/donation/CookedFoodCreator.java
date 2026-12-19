package com.fooddonation.model.donation;

public final class CookedFoodCreator extends DonationCreator {
    @Override
    protected Donation createDonation(DonationRequest data) {
        return new CookedFoodDonation();
    }
}
