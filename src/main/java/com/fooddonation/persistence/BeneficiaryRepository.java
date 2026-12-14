package com.fooddonation.persistence;

import com.fooddonation.model.beneficiary.Beneficiary;
import com.fooddonation.model.beneficiary.Distribution;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Beneficiaries and distributions tables. (owner: Resha) */
public class BeneficiaryRepository {
    private final DatabaseConnection db;

    public BeneficiaryRepository(DatabaseConnection db) {
        this.db = db;
    }

    public Beneficiary save(Beneficiary beneficiary) {
        throw new UnsupportedOperationException("TODO Phase 2 (Resha)");
    }

    public void update(Beneficiary beneficiary) {
        throw new UnsupportedOperationException("TODO Phase 2 (Resha)");
    }

    public void delete(long id) {
        throw new UnsupportedOperationException("TODO Phase 2 (Resha)");
    }

    public Optional<Beneficiary> findById(long id) {
        throw new UnsupportedOperationException("TODO Phase 2 (Resha)");
    }

    public List<Beneficiary> findAll() {
        throw new UnsupportedOperationException("TODO Phase 2 (Resha)");
    }

    public Distribution saveDistribution(Distribution distribution) {
        throw new UnsupportedOperationException("TODO Phase 2 (Resha)");
    }

    public List<Distribution> findDistributionsByBeneficiary(long beneficiaryId) {
        throw new UnsupportedOperationException("TODO Phase 2 (Resha)");
    }

    public List<Distribution> findDistributions(LocalDate from, LocalDate to) {
        throw new UnsupportedOperationException("TODO Phase 2 (Resha)");
    }
}
