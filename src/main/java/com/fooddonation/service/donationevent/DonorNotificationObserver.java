package com.fooddonation.service.donationevent;

import com.fooddonation.notification.NotificationService;

/** Tells the donor when their donation's status changes is approved or rejected (with the reason). */
public class DonorNotificationObserver implements DonationObserver {
    private final NotificationService notifications;

    public DonorNotificationObserver(NotificationService notifications) {
        this.notifications = notifications;
    }

    @Override
    public void update(DonationEvent event) {
        DonationEventType type = event.getType();
        if (type == DonationEventType.DONATION_APPROVED || type == DonationEventType.STATUS_CHANGED
                || type == DonationEventType.DONATION_REJECTED) {
            notifications.notifyByPreference(event.getDonation().getDonor().toRecipient(),
                    MessageTemplates.subject(event.getType()), event.getMessage());
        }
    }
}
