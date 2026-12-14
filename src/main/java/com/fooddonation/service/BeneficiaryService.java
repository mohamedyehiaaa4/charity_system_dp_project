package com.fooddonation.service;

import com.fooddonation.model.beneficiary.Beneficiary;
import com.fooddonation.model.beneficiary.Distribution;
import com.fooddonation.model.beneficiary.ImpactReport;
import com.fooddonation.model.user.User;
import com.fooddonation.persistence.BeneficiaryRepository;
import com.fooddonation.persistence.DonationRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/** BEN-1..4: beneficiaries, distributions and the impact report. (owner: Resha) */
public class BeneficiaryService {
    private final BeneficiaryRepository beneficiaries;
    private final DonationRepository donations;
    private final Clock clock;

    public BeneficiaryService(BeneficiaryRepository beneficiaries, DonationRepository donations, Clock clock) {
        this.beneficiaries = beneficiaries;
        this.donations = donations;
        this.clock = clock;
    }

    public List<Beneficiary> getAll() {
        throw new UnsupportedOperationException("TODO Phase 2 (Resha)");
    }

    /** Highest priority level first. */
    public List<Beneficiary> getByPriority() {
        throw new UnsupportedOperationException("TODO Phase 2 (Resha)");
    }

    public Beneficiary add(User caller, Beneficiary beneficiary) {
        throw new UnsupportedOperationException("TODO Phase 2 (Resha)");
    }

    public void update(User caller, Beneficiary beneficiary) {
        throw new UnsupportedOperationException("TODO Phase 2 (Resha)");
    }

    public void remove(User caller, long id) {
        throw new UnsupportedOperationException("TODO Phase 2 (Resha)");
    }

    /** BEN-3: only delivered food donations can be distributed. */
    public Distribution recordDistribution(User caller, long donationId, long beneficiaryId, double quantity) {
        throw new UnsupportedOperationException("TODO Phase 2 (Resha)");
    }

    public List<Distribution> getHistory(long beneficiaryId) {
        throw new UnsupportedOperationException("TODO Phase 2 (Resha)");
    }

    public ImpactReport impactReport(User caller, LocalDate from, LocalDate to) {
        throw new UnsupportedOperationException("TODO Phase 2 (Resha)");
    }
}
