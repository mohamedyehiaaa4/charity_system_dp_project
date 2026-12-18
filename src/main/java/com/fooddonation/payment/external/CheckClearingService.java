package com.fooddonation.payment.external;

import java.util.UUID;

/**
 * Simulated check clearing service: the Adaptee for check payments. It takes a double and returns a
 * slip instead of throwing. Treat it as code we can't change.
 */
public class CheckClearingService {

    public ClearanceSlip submit(String checkNumber, String bankName, double amount) {
        boolean cleared = true;
        // the check number must be only digits, at least 6 of them
        if (checkNumber == null || !checkNumber.matches("\\d{6,}")) {
            cleared = false;
        }
        // the bank name must be filled in
        if (bankName == null || bankName.isBlank()) {
            cleared = false;
        }
        // the amount must be more than zero
        if (amount <= 0) {
            cleared = false;
        }
        String slipId = "SLIP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String note;
        if (cleared) {
            note = "Cleared";
        } else {
            note = "Rejected: check details are invalid";
        }
        return new ClearanceSlip(slipId, cleared, note);
    }
}
