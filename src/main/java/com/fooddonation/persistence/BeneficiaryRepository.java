package com.fooddonation.persistence;

import com.fooddonation.model.beneficiary.Beneficiary;
import com.fooddonation.model.beneficiary.BeneficiaryType;
import com.fooddonation.model.beneficiary.Distribution;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Beneficiaries and distributions tables. (owner: Resha) */
public class BeneficiaryRepository {
    private final DatabaseConnection db;
    private final DonationRepository donations;   // to load the donation each distribution came from

    public BeneficiaryRepository(DatabaseConnection db, DonationRepository donations) {
        this.db = db;
        this.donations = donations;
    }

    // ---------------------------------------------------------------- beneficiaries

    /** Adds a new row and gives the beneficiary the id the database made for it. */
    public Beneficiary save(Beneficiary beneficiary) {
        String sql = "INSERT INTO beneficiaries (name, type, address, contact, family_size, priority_level, needs) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        synchronized (db) {
            try (PreparedStatement statement = db.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                fill(statement, beneficiary);
                statement.executeUpdate();
                try (ResultSet keys = statement.getGeneratedKeys()) {
                    keys.next();
                    beneficiary.setId(keys.getLong(1));
                }
                return beneficiary;
            } catch (SQLException e) {
                throw new IllegalStateException("Could not save beneficiary " + beneficiary.getName(), e);
            }
        }
    }

    public void update(Beneficiary beneficiary) {
        String sql = "UPDATE beneficiaries SET name = ?, type = ?, address = ?, contact = ?, family_size = ?, "
                + "priority_level = ?, needs = ? WHERE id = ?";
        synchronized (db) {
            try (PreparedStatement statement = db.getConnection().prepareStatement(sql)) {
                fill(statement, beneficiary);
                statement.setLong(8, beneficiary.getId());
                statement.executeUpdate();
            } catch (SQLException e) {
                throw new IllegalStateException("Could not update beneficiary " + beneficiary.getId(), e);
            }
        }
    }

    /** Fails if the beneficiary has distributions: the foreign key keeps the history. */
    public void delete(long id) {
        synchronized (db) {
            try (PreparedStatement statement = db.getConnection().prepareStatement("DELETE FROM beneficiaries WHERE id = ?")) {
                statement.setLong(1, id);
                statement.executeUpdate();
            } catch (SQLException e) {
                throw new IllegalStateException("Could not delete beneficiary " + id, e);
            }
        }
    }

    public Optional<Beneficiary> findById(long id) {
        synchronized (db) {
            try (PreparedStatement statement = db.getConnection().prepareStatement("SELECT * FROM beneficiaries WHERE id = ?")) {
                statement.setLong(1, id);
                try (ResultSet row = statement.executeQuery()) {
                    return row.next() ? Optional.of(toBeneficiary(row)) : Optional.empty();
                }
            } catch (SQLException e) {
                throw new IllegalStateException("Could not load beneficiary " + id, e);
            }
        }
    }

    /** Every beneficiary, by name. */
    public List<Beneficiary> findAll() {
        synchronized (db) {
            try (PreparedStatement statement = db.getConnection().prepareStatement("SELECT * FROM beneficiaries ORDER BY name");
                 ResultSet row = statement.executeQuery()) {
                List<Beneficiary> all = new ArrayList<>();
                while (row.next()) {
                    all.add(toBeneficiary(row));
                }
                return all;
            } catch (SQLException e) {
                throw new IllegalStateException("Could not load beneficiaries", e);
            }
        }
    }

    // ---------------------------------------------------------------- distributions

    /** Adds a new row and gives the distribution the id the database made for it. */
    public Distribution saveDistribution(Distribution distribution) {
        String sql = "INSERT INTO distributions (donation_id, beneficiary_id, quantity, distributed_on, notes) "
                + "VALUES (?, ?, ?, ?, ?)";
        synchronized (db) {
            try (PreparedStatement statement = db.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                statement.setLong(1, distribution.getDonation().getId());
                statement.setLong(2, distribution.getBeneficiary().getId());
                statement.setDouble(3, distribution.getQuantity());
                statement.setString(4, distribution.getDistributedOn().toString());   // ISO text, e.g. 2026-12-21
                statement.setString(5, distribution.getNotes());
                statement.executeUpdate();
                try (ResultSet keys = statement.getGeneratedKeys()) {
                    keys.next();
                    distribution.setId(keys.getLong(1));
                }
                return distribution;
            } catch (SQLException e) {
                throw new IllegalStateException("Could not save distribution for donation "
                        + distribution.getDonation().getId(), e);
            }
        }
    }

    /** One beneficiary's history, newest first. */
    public List<Distribution> findDistributionsByBeneficiary(long beneficiaryId) {
        return findDistributions("SELECT * FROM distributions WHERE beneficiary_id = ? ORDER BY distributed_on DESC, id DESC",
                beneficiaryId);
    }

    /** Every distribution from one donation, oldest first. */
    public List<Distribution> findDistributionsByDonation(long donationId) {
        return findDistributions("SELECT * FROM distributions WHERE donation_id = ? ORDER BY id", donationId);
    }

    /** Distributions between two dates, both days included, oldest first. */
    public List<Distribution> findDistributions(LocalDate from, LocalDate to) {
        // ISO dates sort the same as text, so BETWEEN works on the stored strings
        return findDistributions("SELECT * FROM distributions WHERE distributed_on BETWEEN ? AND ? ORDER BY distributed_on, id",
                from.toString(), to.toString());
    }

    // ---------------------------------------------------------------- rows -> objects

    private List<Distribution> findDistributions(String sql, Object... params) {
        List<Distribution> result = new ArrayList<>();
        List<Long> donationIds = new ArrayList<>();
        List<Long> beneficiaryIds = new ArrayList<>();
        synchronized (db) {
            try (PreparedStatement statement = db.getConnection().prepareStatement(sql)) {
                for (int i = 0; i < params.length; i++) {
                    statement.setObject(i + 1, params[i]);
                }
                try (ResultSet row = statement.executeQuery()) {
                    while (row.next()) {
                        Distribution distribution = new Distribution();
                        distribution.setId(row.getLong("id"));
                        distribution.setQuantity(row.getDouble("quantity"));
                        distribution.setDistributedOn(LocalDate.parse(row.getString("distributed_on")));
                        distribution.setNotes(row.getString("notes"));
                        result.add(distribution);
                        donationIds.add(row.getLong("donation_id"));
                        beneficiaryIds.add(row.getLong("beneficiary_id"));
                    }
                }
            } catch (SQLException e) {
                throw new IllegalStateException("Could not load distributions", e);
            }
        }
        // the rows are closed now, so loading the donation and beneficiary can run their own queries
        Map<Long, Beneficiary> beneficiaries = new HashMap<>();
        for (int i = 0; i < result.size(); i++) {
            long donationId = donationIds.get(i);
            result.get(i).setDonation(donations.findById(donationId)
                    .orElseThrow(() -> new IllegalStateException("Distribution points to missing donation " + donationId)));
            result.get(i).setBeneficiary(beneficiaries.computeIfAbsent(beneficiaryIds.get(i),
                    id -> findById(id).orElseThrow(() -> new IllegalStateException("Missing beneficiary " + id))));
        }
        return result;
    }

    // the 7 columns save and update share, in the same order
    private static void fill(PreparedStatement statement, Beneficiary b) throws SQLException {
        statement.setString(1, b.getName());
        statement.setString(2, b.getType().name());   // FAMILY -> "FAMILY"
        statement.setString(3, b.getAddress());
        statement.setString(4, b.getContact());
        statement.setInt(5, b.getFamilySize());
        statement.setInt(6, b.getPriorityLevel());
        statement.setString(7, b.getNeeds());
    }

    private static Beneficiary toBeneficiary(ResultSet row) throws SQLException {
        Beneficiary b = new Beneficiary();
        b.setId(row.getLong("id"));
        b.setName(row.getString("name"));
        b.setType(BeneficiaryType.valueOf(row.getString("type")));
        b.setAddress(row.getString("address"));
        b.setContact(row.getString("contact"));
        b.setFamilySize(row.getInt("family_size"));
        b.setPriorityLevel(row.getInt("priority_level"));
        b.setNeeds(row.getString("needs"));
        return b;
    }
}
