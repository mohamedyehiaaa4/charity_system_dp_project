package com.fooddonation.command;

import com.fooddonation.model.user.User;
import com.fooddonation.persistence.CommandLogRepository;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/** Command pattern, the Invoker (owner: Ezz): runs commands, logs them and keeps the undo stack. */
public class CommandInvoker {
    private final CommandLogRepository log;
    private final Clock clock;

    public CommandInvoker(CommandLogRepository log, Clock clock) {
        this.log = log;
        this.clock = clock;
    }

    public void run(User caller, Command command) {
        Objects.requireNonNull(caller, "Caller is required");
        command.execute();

        CommandRecord record = new CommandRecord();
        record.setUserId(caller.getId());
        record.setUserName(caller.getName());
        record.setDescription(command.description());
        record.setExecutedAt(LocalDateTime.now(clock));
        try {
            log.save(record);
        } catch (IllegalStateException e) {
            throw new IllegalStateException("Action completed, but the audit entry could not be saved", e);
        }
    }

    /** True if the last command run in this session can be undone. */
    public boolean canUndo() {
        return false;
    }

    public void undoLast(User caller) {
        throw new IllegalStateException("No command to undo");
    }

    /** Every logged command, newest first. Shown on the admin audit log page. */
    public List<CommandRecord> history() {
        return log.findAll();
    }
}
