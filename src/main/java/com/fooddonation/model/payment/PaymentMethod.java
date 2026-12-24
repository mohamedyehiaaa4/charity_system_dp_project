package com.fooddonation.model.payment;

/** PAY-1: how a money donation is paid. */
public enum PaymentMethod {
    ONLINE("Card"),
    CHECK("Check");

    private final String label;

    PaymentMethod(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
