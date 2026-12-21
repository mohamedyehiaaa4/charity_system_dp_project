package com.fooddonation.notification;

import java.time.Clock;
import java.time.LocalDateTime;

/** Concrete strategy: puts the message in the recipient's in-app inbox. */
public class InAppNotification implements NotificationStrategy {
    private final InAppInbox inbox;
    private final Clock clock;

    public InAppNotification(InAppInbox inbox, Clock clock) {
        this.inbox = inbox;
        this.clock = clock;
    }

    @Override
    public void send(Recipient recipient, String subject, String message) {
        inbox.add(new InboxMessage(recipient.getId(), subject, message, LocalDateTime.now(clock)));
    }
}
