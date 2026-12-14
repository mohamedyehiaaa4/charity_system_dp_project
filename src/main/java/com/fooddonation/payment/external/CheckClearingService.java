package com.fooddonation.payment.external;

import java.util.UUID;

/**
 * Simulated check clearing service: the Adaptee for check payments. It takes a double and returns a
 * slip instead of throwing. Treat it as code we can't change.
 */
public class CheckClearingService {

    public ClearanceSlip submit(String checkNumber, String bankName, double amount) {
        boolean cleared = checkNumber != null && checkNumber.matches("\\d{6,}")
                && bankName != null && !bankName.isBlank() && amount > 0;
        String slipId = "SLIP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return new ClearanceSlip(slipId, cleared, cleared ? "Cleared" : "Rejected: check details are invalid");
    }
}
