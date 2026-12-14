package com.fooddonation.document;

import com.fooddonation.model.user.Volunteer;

import java.time.LocalDate;

/** VOL-3: a certificate for the hours a volunteer worked. (owner: Resha) */
public class VolunteerCertificateDocument extends DocumentGenerator {
    private final Volunteer volunteer;
    private final double totalHours;
    private final LocalDate issuedOn;

    public VolunteerCertificateDocument(Volunteer volunteer, double totalHours, LocalDate issuedOn) {
        this.volunteer = volunteer;
        this.totalHours = totalHours;
        this.issuedOn = issuedOn;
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
