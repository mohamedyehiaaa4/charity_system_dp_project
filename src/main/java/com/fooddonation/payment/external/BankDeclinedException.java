package com.fooddonation.payment.external;

/** Thrown by the simulated bank when it refuses a card or a charge. */
public class BankDeclinedException extends RuntimeException {

    public BankDeclinedException(String message) {
        super(message);
    }
}
