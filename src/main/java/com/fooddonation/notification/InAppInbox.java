package com.fooddonation.notification;

import com.fooddonation.persistence.DatabaseConnection;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Stores in-app notifications and their read status for each recipient. */
public class InAppInbox {
    private final DatabaseConnection db;

    public InAppInbox(DatabaseConnection db) {
        this.db = db;
    }

    public void add(InboxMessage message) {
        String sql = "INSERT INTO inbox_messages (recipient_id, subject, body, sent_at) VALUES (?, ?, ?, ?)";
        synchronized (db) {
            try (var statement = db.getConnection().prepareStatement(sql)) {
                statement.setString(1, message.getRecipientId());
                statement.setString(2, message.getSubject());
                statement.setString(3, message.getMessage());
                statement.setString(4, message.getSentAt().toString());
                statement.executeUpdate();
            } catch (SQLException e) {
                throw new IllegalStateException("Could not save inbox message", e);
            }
        }
    }

    /** Returns this recipient's messages, oldest first. */
    public List<InboxMessage> getMessages(String recipientId) {
        String sql = "SELECT id, subject, body, sent_at, is_read FROM inbox_messages "
                + "WHERE recipient_id = ? ORDER BY id";
        List<InboxMessage> messages = new ArrayList<>();
        synchronized (db) {
            try (var statement = db.getConnection().prepareStatement(sql)) {
                statement.setString(1, recipientId);
                try (var rows = statement.executeQuery()) {
                    while (rows.next()) {
                        var message = new InboxMessage(recipientId, rows.getString("subject"),
                                rows.getString("body"), LocalDateTime.parse(rows.getString("sent_at")));
                        message.setId(rows.getLong("id"));
                        message.setRead(rows.getBoolean("is_read"));
                        messages.add(message);
                    }
                }
            } catch (SQLException e) {
                throw new IllegalStateException("Could not load inbox messages", e);
            }
        }
        return messages;
    }

    public void markRead(String recipientId, InboxMessage message) {
        String sql = "UPDATE inbox_messages SET is_read = 1 WHERE id = ? AND recipient_id = ?";
        synchronized (db) {
            try (var statement = db.getConnection().prepareStatement(sql)) {
                statement.setLong(1, message.getId());
                statement.setString(2, recipientId);
                if (statement.executeUpdate() > 0) {
                    message.setRead(true);
                }
            } catch (SQLException e) {
                throw new IllegalStateException("Could not mark inbox message as read", e);
            }
        }
    }
}
