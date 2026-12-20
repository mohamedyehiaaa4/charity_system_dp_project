package com.fooddonation.document;

import com.fooddonation.model.user.Volunteer;

import java.time.LocalDate;
import java.util.stream.Collectors;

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
        return "Certificate of volunteering";
    }

    @Override
    protected String body() {
        String text = "This certifies that " + volunteer.getName() + " has given "
                + number(totalHours) + (totalHours == 1 ? " hour" : " hours")
                + " of volunteer work to the Kheir food charity.";
        if (!volunteer.getSkills().isEmpty()) {
            text += "\nSkills: " + volunteer.getSkills().stream()
                    .map(DocumentGenerator::label).collect(Collectors.joining(", "));
        }
        return text + "\nIssued on: " + issuedOn.format(DATE);
    }

    @Override
    protected String footer() {
        return "Thank you for your time and effort.\n\n______________________\nKheir coordinator";
    }
}
