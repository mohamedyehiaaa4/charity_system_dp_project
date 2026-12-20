package com.fooddonation.service;

import com.fooddonation.model.beneficiary.Beneficiary;
import com.fooddonation.model.beneficiary.BeneficiaryType;
import com.fooddonation.model.beneficiary.Distribution;
import com.fooddonation.model.beneficiary.ImpactReport;
import com.fooddonation.model.donation.Donation;
import com.fooddonation.model.donation.FoodDonation;
import com.fooddonation.model.lookup.DonationStatus;
import com.fooddonation.model.user.Role;
import com.fooddonation.model.user.User;
import com.fooddonation.persistence.BeneficiaryRepository;
import com.fooddonation.persistence.DonationRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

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
        return beneficiaries.findAll();
    }

    /** Highest priority level first; same level by name. */
    public List<Beneficiary> getByPriority() {
        return beneficiaries.findAll().stream()
                .sorted(Comparator.comparingInt(Beneficiary::getPriorityLevel).reversed()
                        .thenComparing(Beneficiary::getName, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public Beneficiary add(User caller, Beneficiary beneficiary) {
        requireCoordinator(caller);
        validate(beneficiary);
        return beneficiaries.save(beneficiary);
    }

    public void update(User caller, Beneficiary beneficiary) {
        requireCoordinator(caller);
        validate(beneficiary);
        find(beneficiary.getId());   // must exist
        beneficiaries.update(beneficiary);
    }

    /** A beneficiary with distributions is kept, so the history and the impact report stay correct. */
    public void remove(User caller, long id) {
        requireCoordinator(caller);
        Beneficiary beneficiary = find(id);
        if (!beneficiaries.findDistributionsByBeneficiary(id).isEmpty()) {
            throw new IllegalStateException(beneficiary.getName() + " has received food, so they can't be deleted");
        }
        beneficiaries.delete(id);
    }

    /** BEN-3: only delivered food donations can be distributed. */
    public Distribution recordDistribution(User caller, long donationId, long beneficiaryId, double quantity) {
        requireCoordinator(caller);
        if (!(quantity > 0)) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
        Donation donation = donations.findById(donationId)
                .orElseThrow(() -> new IllegalArgumentException("Donation #" + donationId + " doesn't exist"));
        if (!(donation.getBaseDonation() instanceof FoodDonation food)) {
            throw new IllegalArgumentException("Only food donations can be given to beneficiaries");
        }
        if (!DonationStatus.DELIVERED.equals(donation.getStatus().getName())) {
            throw new IllegalStateException("Donation #" + donationId + " must be delivered first (it is "
                    + donation.getStatus().getName() + ")");
        }
        double left = remaining(donation);
        if (quantity > left + 1e-9) {   // tiny margin: 0.1 + 0.2 isn't exactly 0.3 in a double
            throw new IllegalArgumentException("Only " + BigDecimal.valueOf(left).stripTrailingZeros().toPlainString()
                    + " " + food.getUnit().name().toLowerCase()
                    + " of donation #" + donationId + " is left to give out");
        }

        Distribution distribution = new Distribution();
        distribution.setDonation(donation);
        distribution.setBeneficiary(find(beneficiaryId));
        distribution.setQuantity(quantity);
        distribution.setDistributedOn(LocalDate.now(clock));
        return beneficiaries.saveDistribution(distribution);
    }

    /** For the screen: delivered food donations that still have something left to give out. */
    public List<Donation> getDistributableDonations() {
        return donations.findAll().stream()
                .filter(d -> d.getBaseDonation() instanceof FoodDonation)
                .filter(d -> DonationStatus.DELIVERED.equals(d.getStatus().getName()))
                .filter(d -> remaining(d) > 1e-9)
                .toList();
    }

    /** How much of a food donation hasn't been given out yet. */
    public double remaining(Donation donation) {
        double given = beneficiaries.findDistributionsByDonation(donation.getId()).stream()
                .mapToDouble(Distribution::getQuantity).sum();
        return ((FoodDonation) donation.getBaseDonation()).getQuantity() - given;
    }

    /** BEN-3: one beneficiary's history, newest first. */
    public List<Distribution> getHistory(long beneficiaryId) {
        return beneficiaries.findDistributionsByBeneficiary(beneficiaryId);
    }

    /** BEN-4: what was given out between two dates, both days included. */
    public ImpactReport impactReport(User caller, LocalDate from, LocalDate to) {
        requireCoordinator(caller);
        if (from == null || to == null) {
            throw new IllegalArgumentException("Choose both dates");
        }
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("The start date must be on or before the end date");
        }

        List<Distribution> given = beneficiaries.findDistributions(from, to);
        Set<Long> served = new HashSet<>();
        Map<BeneficiaryType, Integer> servedByType = new EnumMap<>(BeneficiaryType.class);
        for (Distribution d : given) {
            if (served.add(d.getBeneficiary().getId())) {   // count each beneficiary once
                servedByType.merge(d.getBeneficiary().getType(), 1, Integer::sum);
            }
        }

        ImpactReport report = new ImpactReport();
        report.setFrom(from);
        report.setTo(to);
        report.setBeneficiariesServed(served.size());
        report.setDistributionCount(given.size());
        // ponytail: adds quantities across units (kg + pieces); split by Unit if the report needs it
        report.setTotalQuantity(given.stream().mapToDouble(Distribution::getQuantity).sum());
        report.setServedByType(servedByType);
        return report;
    }

    // ---------------------------------------------------------------- helpers

    private Beneficiary find(long id) {
        return beneficiaries.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Beneficiary #" + id + " doesn't exist"));
    }

    private static void validate(Beneficiary b) {
        if (b == null) {
            throw new IllegalArgumentException("Beneficiary is required");
        }
        if (b.getName() == null || b.getName().isBlank()) {
            throw new IllegalArgumentException("Name is required");
        }
        if (b.getType() == null) {
            throw new IllegalArgumentException("Choose a type");
        }
        if (b.getFamilySize() < 1) {
            throw new IllegalArgumentException("Family size must be at least 1");
        }
        if (b.getPriorityLevel() < 1 || b.getPriorityLevel() > 5) {
            throw new IllegalArgumentException("Priority level must be from 1 (lowest) to 5 (highest)");
        }
        b.setName(b.getName().trim());
    }

    // no proxy wraps this service, so it checks the role itself (like PaymentService)
    private static void requireCoordinator(User caller) {
        if (caller == null || caller.getRole() != Role.COORDINATOR) {
            throw new SecurityException("Only coordinators can manage beneficiaries");
        }
    }
}
