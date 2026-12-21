package com.fooddonation.notification;

import java.util.Map;

/**
 * Strategy pattern: the Context. It sends every message through a {@link NotificationStrategy}
 * and never knows which concrete channel it is using.
 */
public class NotificationService {
    private final Map<ChannelType, NotificationStrategy> strategies;

    /**
     * @param strategies one strategy per channel
     * @throws IllegalArgumentException if there is no {@code IN_APP} strategy (it is the fallback)
     */
    public NotificationService(Map<ChannelType, NotificationStrategy> strategies) {
        if (!strategies.containsKey(ChannelType.IN_APP)) {
            throw new IllegalArgumentException("An IN_APP strategy is required as the fallback");
        }
        this.strategies = Map.copyOf(strategies);
    }

    /** Sends using the recipient's preferred channel. */
    public void notifyByPreference(Recipient recipient, String subject, String message) {
        strategyFor(recipient.getPreferredChannel()).send(recipient, subject, message);
    }

    /** The strategy for the channel, or {@code IN_APP} if the channel is missing or has no strategy. */
    private NotificationStrategy strategyFor(ChannelType channel) {
        if (channel == null || !strategies.containsKey(channel)) {
            return strategies.get(ChannelType.IN_APP);
        }
        return strategies.get(channel);
    }
}
