package com.fooddonation.persistence;

import com.fooddonation.command.CommandRecord;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** command_log table: the audit log. (owner: Ezz) */
public class CommandLogRepository {
    private final DatabaseConnection db;

    public CommandLogRepository(DatabaseConnection db) {
        this.db = db;
    }

    public CommandRecord save(CommandRecord record) {
        String sql = "INSERT INTO command_log (user_id, description, executed_at) VALUES (?, ?, ?) RETURNING id";
        synchronized (db) {
            try (PreparedStatement statement = db.getConnection().prepareStatement(sql)) {
                statement.setLong(1, record.getUserId());
                statement.setString(2, record.getDescription());
                statement.setString(3, record.getExecutedAt().toString());
                try (ResultSet row = statement.executeQuery()) {
                    if (!row.next()) {
                        throw new IllegalStateException("No command log ID returned");
                    }
                    record.setId(row.getLong("id"));
                    return record;
                }
            } catch (SQLException e) {
                throw new IllegalStateException("Could not save command history", e);
            }
        }
    }

    /** Newest first. */
    public List<CommandRecord> findAll() {
        String sql = """
                SELECT c.id, c.user_id, u.name, c.description, c.executed_at
                FROM command_log c JOIN users u ON u.id = c.user_id
                ORDER BY c.executed_at DESC, c.id DESC
                """;
        synchronized (db) {
            try (PreparedStatement statement = db.getConnection().prepareStatement(sql);
                 ResultSet row = statement.executeQuery()) {
                List<CommandRecord> records = new ArrayList<>();
                while (row.next()) {
                    CommandRecord record = new CommandRecord();
                    record.setId(row.getLong("id"));
                    record.setUserId(row.getLong("user_id"));
                    record.setUserName(row.getString("name"));
                    record.setDescription(row.getString("description"));
                    record.setExecutedAt(LocalDateTime.parse(row.getString("executed_at")));
                    records.add(record);
                }
                return records;
            } catch (SQLException e) {
                throw new IllegalStateException("Could not read command history", e);
            }
        }
    }
}
