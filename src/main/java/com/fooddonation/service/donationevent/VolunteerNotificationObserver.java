package com.fooddonation.service.donationevent;

import com.fooddonation.model.user.Volunteer;
import com.fooddonation.notification.NotificationService;
import com.fooddonation.persistence.VolunteerRepository;

/** Tells every volunteer about a new donation, so someone can plan the pickup. */
public class VolunteerNotificationObserver implements DonationObserver {
    private final NotificationService notifications;
    private final VolunteerRepository volunteers;

    public VolunteerNotificationObserver(NotificationService notifications, VolunteerRepository volunteers) {
        this.notifications = notifications;
        this.volunteers = volunteers;
    }

    @Override
    public void update(DonationEvent event) {
        if (event.getType() != DonationEventType.DONATION_SUBMITTED) {
            return;
        }
        for (Volunteer volunteer : volunteers.findAllVolunteers()) {
            if (!volunteer.isActive()) {
                continue;
            }
            // one failed send must not stop the other volunteers from hearing about the donation
            try {
                notifications.notifyByPreference(volunteer.toRecipient(),
                        MessageTemplates.subject(event.getType()), event.getMessage());
            } catch (RuntimeException e) {
                System.err.println("Could not notify volunteer " + volunteer.getId() + ": " + e.getMessage());
            }
        }
    }
}
