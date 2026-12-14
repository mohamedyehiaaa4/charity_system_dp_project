package com.fooddonation.document;

import com.fooddonation.model.beneficiary.ImpactReport;

/** BEN-4: the impact report. (owner: Resha) */
public class ImpactReportDocument extends DocumentGenerator {
    private final ImpactReport report;

    public ImpactReportDocument(ImpactReport report) {
        this.report = report;
    }

    @Override
    protected String title() {
        throw new UnsupportedOperationException("TODO Phase 2 (Resha)");
    }

    @Override
    protected String body() {
        throw new UnsupportedOperationException("TODO Phase 2 (Resha)");
    }
}
