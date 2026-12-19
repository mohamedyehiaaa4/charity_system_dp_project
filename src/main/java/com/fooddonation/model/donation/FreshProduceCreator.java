package com.fooddonation.model.donation;

public final class FreshProduceCreator extends DonationCreator {
    @Override
    protected Donation createDonation(DonationRequest data) {
        return new FreshProduceDonation();
    }
}
