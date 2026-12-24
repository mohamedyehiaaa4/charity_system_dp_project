package com.fooddonation.persistence;

import com.fooddonation.model.payment.Payment;
import com.fooddonation.model.payment.PaymentMethod;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PaymentRepository {
    private final DatabaseConnection db;

    public PaymentRepository(DatabaseConnection db) {
        this.db = db;
    }

    /** Adds a new row and gives the payment the id the database made for it. */
    public Payment save(Payment payment) {
        String sql = "INSERT INTO payments (donation_id, method, amount, reference, paid_at, successful) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        synchronized (db) {
            try (PreparedStatement statement = db.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                statement.setLong(1, payment.getDonationId());
                statement.setString(2, payment.getMethod().name());          // ONLINE -> "ONLINE"
                statement.setString(3, payment.getAmount().toPlainString()); // 250.50 -> "250.50"
                statement.setString(4, payment.getReference());              // may be null for a declined card
                statement.setString(5, payment.getPaidAt().toString());      // ISO text, e.g. 2026-12-16T19:59:35
                statement.setInt(6, payment.isSuccessful() ? 1 : 0);         // true -> 1, false -> 0
                statement.executeUpdate();

                try (ResultSet keys = statement.getGeneratedKeys()) {
                    keys.next();
                    payment.setId(keys.getLong(1));
                }
                return payment;
            } catch (SQLException e) {
                throw new IllegalStateException("Could not save payment for donation " + payment.getDonationId(), e);
            }
        }
    }

    /** Every payment attempt for one donation, oldest first. */
    public List<Payment> findByDonation(long donationId) {
        synchronized (db) {
            try (PreparedStatement statement = db.getConnection()
                    .prepareStatement("SELECT * FROM payments WHERE donation_id = ? ORDER BY id")) {
                statement.setLong(1, donationId);
                return toPayments(statement);
            } catch (SQLException e) {
                throw new IllegalStateException("Could not load payments for donation " + donationId, e);
            }
        }
    }

    /** A donor's payment attempts, oldest first. */
    public List<Payment> findByDonor(long donorId) {
        String sql = "SELECT p.* FROM payments p JOIN donations d ON d.id = p.donation_id "
                + "WHERE d.donor_id = ? ORDER BY p.id";
        synchronized (db) {
            try (PreparedStatement statement = db.getConnection().prepareStatement(sql)) {
                statement.setLong(1, donorId);
                return toPayments(statement);
            } catch (SQLException e) {
                throw new IllegalStateException("Could not load donor payment methods", e);
            }
        }
    }

    /** Every payment, oldest first. */
    public List<Payment> findAll() {
        synchronized (db) {
            try (PreparedStatement statement = db.getConnection().prepareStatement("SELECT * FROM payments ORDER BY id")) {
                return toPayments(statement);
            } catch (SQLException e) {
                throw new IllegalStateException("Could not load payments", e);
            }
        }
    }

    // runs the query and turns every row into a Payment
    private List<Payment> toPayments(PreparedStatement statement) throws SQLException {
        List<Payment> payments = new ArrayList<>();
        try (ResultSet row = statement.executeQuery()) {
            while (row.next()) {
                payments.add(toPayment(row));
            }
        }
        return payments;
    }

    // one database row -> one Payment (the reverse of save)
    private Payment toPayment(ResultSet row) throws SQLException {
        Payment payment = new Payment();
        payment.setId(row.getLong("id"));
        payment.setDonationId(row.getLong("donation_id"));
        payment.setMethod(PaymentMethod.valueOf(row.getString("method")));   // "ONLINE" -> ONLINE
        payment.setAmount(new BigDecimal(row.getString("amount")));         // "250.50" -> 250.50
        payment.setReference(row.getString("reference"));
        payment.setPaidAt(LocalDateTime.parse(row.getString("paid_at")));
        payment.setSuccessful(row.getInt("successful") == 1);               // 1 -> true
        return payment;
    }
}
