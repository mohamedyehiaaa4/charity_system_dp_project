package com.fooddonation.service;

import com.fooddonation.model.donation.MoneyDonation;
import com.fooddonation.model.payment.Payment;
import com.fooddonation.model.payment.PaymentDetails;
import com.fooddonation.model.payment.PaymentMethod;
import com.fooddonation.model.payment.PaymentResult;
import com.fooddonation.model.user.Role;
import com.fooddonation.model.user.User;
import com.fooddonation.payment.PaymentGateway;
import com.fooddonation.persistence.PaymentRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * PAY-1: pays money donations through the PaymentGateway for the chosen method.
 * Adapter pattern, the Client: it only knows PaymentGateway, never the bank or the check service.
 */
public class PaymentService {
    private final PaymentRepository payments;
    private final Map<PaymentMethod, PaymentGateway> gateways;
    private final Clock clock;

    public PaymentService(PaymentRepository payments, Map<PaymentMethod, PaymentGateway> gateways, Clock clock) {
        this.payments = payments;
        this.gateways = gateways;
        this.clock = clock;
    }

    /** Records the payment whether it succeeds or not. */
    public synchronized Payment pay(User caller, MoneyDonation donation, PaymentDetails details) {
        // 1. check the input
        if (donation == null) {
            throw new IllegalArgumentException("Donation is required");
        }
        if (donation.getAmount() == null || donation.getAmount().signum() <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        if (details == null) {
            throw new IllegalArgumentException("Payment details are required");
        }

        // 2. only the donor who made the donation can pay for it
        if (caller == null || donation.getDonor() == null || caller.getId() != donation.getDonor().getId()) {
            throw new SecurityException("You can only pay for your own donations");
        }

        if (payments.findByDonation(donation.getId()).stream().anyMatch(Payment::isSuccessful)) {
            throw new IllegalStateException("This donation has already been paid");
        }

        // 3. pick the adapter for the chosen method (online or check)
        PaymentGateway gateway = gateways.get(details.getMethod());
        if (gateway == null) {
            throw new IllegalArgumentException("Unsupported payment method: " + details.getMethod());
        }

        // 4. pay: the adapter hides how the bank or the check service works
        PaymentResult result = gateway.pay(donation.getAmount(), details);

        // 5. turn the result into a Payment
        Payment payment = new Payment();
        payment.setDonationId(donation.getId());
        payment.setMethod(details.getMethod());
        payment.setAmount(donation.getAmount());
        payment.setReference(result.getReference());
        payment.setPaidAt(LocalDateTime.now(clock));
        payment.setSuccessful(result.isSuccessful());
        payment.setMessage(result.getMessage());

        // 6. save it, successful or not
        return payments.save(payment);
    }

    /** The successful method, or the most recent attempted method, for each of the donor's donations. */
    public Map<Long, PaymentMethod> getMyPaymentMethods(User caller) {
        if (caller == null || !caller.isActive() || caller.getRole() != Role.DONOR) {
            throw new SecurityException("Only donors can see their payment methods");
        }
        List<Payment> attempts = payments.findByDonor(caller.getId());
        Map<Long, PaymentMethod> methods = new HashMap<>();
        for (Payment attempt : attempts) {
            methods.put(attempt.getDonationId(), attempt.getMethod());
        }
        for (Payment attempt : attempts) {
            if (attempt.isSuccessful()) {
                methods.put(attempt.getDonationId(), attempt.getMethod());
            }
        }
        return methods;
    }

    public List<Payment> getPayments(User caller, long donationId) {
        requireCoordinator(caller);
        return payments.findByDonation(donationId);
    }

    public List<Payment> getAllPayments(User caller) {
        requireCoordinator(caller);
        return payments.findAll();
    }

    /** Sum of successful payments, for the coordinator dashboard. */
    public BigDecimal totalReceived() {
        BigDecimal total = BigDecimal.ZERO;
        for (Payment payment : payments.findAll()) {
            if (payment.isSuccessful()) {
                total = total.add(payment.getAmount());
            }
        }
        return total;
    }

    private static void requireCoordinator(User caller) {
        if (caller == null || caller.getRole() != Role.COORDINATOR) {
            throw new SecurityException("Only coordinators can see payments");
        }
    }
}
