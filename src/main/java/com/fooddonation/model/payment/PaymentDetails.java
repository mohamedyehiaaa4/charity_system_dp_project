package com.fooddonation.model.payment;

/** What the donor types in to pay: card details for ONLINE, check details for CHECK. */
public class PaymentDetails {
    private final PaymentMethod method;
    private final String cardNumber;
    private final String cardHolder;
    private final String checkNumber;
    private final String bankName;

    private PaymentDetails(PaymentMethod method, String cardNumber, String cardHolder,
                           String checkNumber, String bankName) {
        this.method = method;
        this.cardNumber = cardNumber;
        this.cardHolder = cardHolder;
        this.checkNumber = checkNumber;
        this.bankName = bankName;
    }

    public static PaymentDetails online(String cardNumber, String cardHolder) {
        return new PaymentDetails(PaymentMethod.ONLINE, cardNumber, cardHolder, null, null);
    }

    public static PaymentDetails check(String checkNumber, String bankName) {
        return new PaymentDetails(PaymentMethod.CHECK, null, null, checkNumber, bankName);
    }

    public PaymentMethod getMethod() {
        return method;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public String getCardHolder() {
        return cardHolder;
    }

    public String getCheckNumber() {
        return checkNumber;
    }

    public String getBankName() {
        return bankName;
    }
}
