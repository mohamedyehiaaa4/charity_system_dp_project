package com.fooddonation.persistence;

import com.fooddonation.command.CommandRecord;
import java.util.List;

/** command_log table: the audit log. (owner: Ezz) */
public class CommandLogRepository {
    private final DatabaseConnection db;

    public CommandLogRepository(DatabaseConnection db) {
        this.db = db;
    }

    public CommandRecord save(CommandRecord record) {
        throw new UnsupportedOperationException("TODO Phase 2 (Ezz)");
    }

    /** Newest first. */
    public List<CommandRecord> findAll() {
        throw new UnsupportedOperationException("TODO Phase 2 (Ezz)");
    }
}
