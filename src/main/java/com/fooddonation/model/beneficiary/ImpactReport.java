package com.fooddonation.model.beneficiary;

import java.time.LocalDate;
import java.util.EnumMap;
import java.util.Map;

/** BEN-4: what the charity gave out between two dates. */
public class ImpactReport {
    private LocalDate from;
    private LocalDate to;
    private int beneficiariesServed;
    private int distributionCount;
    private double totalQuantity;
    private Map<BeneficiaryType, Integer> servedByType = new EnumMap<>(BeneficiaryType.class);

    public ImpactReport() {
    }

    public LocalDate getFrom() {
        return from;
    }

    public void setFrom(LocalDate from) {
        this.from = from;
    }

    public LocalDate getTo() {
        return to;
    }

    public void setTo(LocalDate to) {
        this.to = to;
    }

    public int getBeneficiariesServed() {
        return beneficiariesServed;
    }

    public void setBeneficiariesServed(int beneficiariesServed) {
        this.beneficiariesServed = beneficiariesServed;
    }

    public int getDistributionCount() {
        return distributionCount;
    }

    public void setDistributionCount(int distributionCount) {
        this.distributionCount = distributionCount;
    }

    public double getTotalQuantity() {
        return totalQuantity;
    }

    public void setTotalQuantity(double totalQuantity) {
        this.totalQuantity = totalQuantity;
    }

    public Map<BeneficiaryType, Integer> getServedByType() {
        return servedByType;
    }

    public void setServedByType(Map<BeneficiaryType, Integer> servedByType) {
        this.servedByType = servedByType;
    }
}
