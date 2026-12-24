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
        return "Impact report " + report.getFrom().format(DATE) + " to " + report.getTo().format(DATE);
    }

    @Override
    protected String body() {
        StringBuilder text = new StringBuilder()
                .append("Beneficiaries served: ").append(report.getBeneficiariesServed()).append('\n')
                .append("Distributions made: ").append(report.getDistributionCount()).append('\n')
                .append("Total quantity given out: ").append(number(report.getTotalQuantity()));
        if (!report.getServedByType().isEmpty()) {
            text.append("\nServed by type:");
            report.getServedByType().forEach((type, count) ->
                    text.append("\n  ").append(label(type)).append(": ").append(count));
        }
        return text.toString();
    }

    @Override
    protected String footer() {
        return "";
    }

    @Override
    protected boolean shouldAddFooter() {
        return false;
    }
}
