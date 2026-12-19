package com.fooddonation.model.donation;

public final class RefrigeratedFoodCreator extends DonationCreator {
    @Override
    protected Donation createDonation(DonationRequest data) {
        return new RefrigeratedFoodDonation();
    }
}
