package com.fooddonation.payment.external;

import java.util.UUID;

/**
 * Simulated third-party bank library: the Adaptee for online payments. Its API deliberately doesn't
 * match ours (card tokens, amounts in cents, exceptions on failure). Treat it as code we can't change.
 * A card number ending in 0000 is always declined, so the failure path can be shown.
 */
public class FakeBankApi {

    public String tokenize(String cardNumber) {
        if (cardNumber == null) {
            throw new IllegalArgumentException("Card number is required");
        }
        String digits = cardNumber.replaceAll("[\\s-]", "");
        if (!digits.matches("\\d{16}")) {
            throw new BankDeclinedException("Card number must have 16 digits");
        }
        return "tok_" + digits.substring(12);
    }

    public String chargeCents(String cardToken, long amountCents) {
        if (amountCents <= 0) {
            throw new BankDeclinedException("Amount must be positive");
        }
        if (cardToken == null || cardToken.endsWith("0000")) {
            throw new BankDeclinedException("Card declined");
        }
        return "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
