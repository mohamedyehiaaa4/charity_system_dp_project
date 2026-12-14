package com.fooddonation.command;

import com.fooddonation.model.user.User;
import com.fooddonation.persistence.CommandLogRepository;

import java.time.Clock;
import java.util.List;

/** Command pattern, the Invoker (owner: Ezz): runs commands, logs them and keeps the undo stack. */
public class CommandInvoker {
    private final CommandLogRepository log;
    private final Clock clock;

    public CommandInvoker(CommandLogRepository log, Clock clock) {
        this.log = log;
        this.clock = clock;
    }

    public void run(User caller, Command command) {
        throw new UnsupportedOperationException("TODO Phase 2 (Ezz)");
    }

    /** True if the last command run in this session can be undone. */
    public boolean canUndo() {
        throw new UnsupportedOperationException("TODO Phase 2 (Ezz)");
    }

    public void undoLast(User caller) {
        throw new UnsupportedOperationException("TODO Phase 2 (Ezz)");
    }

    /** Every logged command, newest first. Shown on the admin audit log page. */
    public List<CommandRecord> history() {
        throw new UnsupportedOperationException("TODO Phase 2 (Ezz)");
    }
}
