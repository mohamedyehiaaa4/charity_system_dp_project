package com.fooddonation.command;

import com.fooddonation.model.user.User;
import com.fooddonation.persistence.CommandLogRepository;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Objects;

/** Command pattern, the Invoker (owner: Ezz): runs commands, logs them and keeps the undo stack. */
public class CommandInvoker {
    private final CommandLogRepository log;
    private final Clock clock;
    private final Deque<Command> undoStack = new ArrayDeque<>();
    private long ownerId;

    public CommandInvoker(CommandLogRepository log, Clock clock) {
        this.log = log;
        this.clock = clock;
    }

    public void run(User caller, Command command) {
        Objects.requireNonNull(caller, "Caller is required");
        command.execute();

        // A successful donation action or a change of actor ends the undo sequence.
        if (!command.isUndoable() || caller.getId() != ownerId) {
            clearUndo();
        }
        if (command.isUndoable()) {
            ownerId = caller.getId();
            undoStack.push(command);
        }
        recordAction(caller, command.description());
    }

    private void recordAction(User caller, String description) {
        CommandRecord record = new CommandRecord();
        record.setUserId(caller.getId());
        record.setUserName(caller.getName());
        record.setDescription(description);
        record.setExecutedAt(LocalDateTime.now(clock));
        try {
            log.save(record);
        } catch (IllegalStateException e) {
            throw new IllegalStateException("Action completed, but the audit entry could not be saved", e);
        }
    }

    /** True if the last command run in this session can be undone. */
    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public String undoDescription() {
        return canUndo() ? undoStack.peek().description() : "";
    }

    public void undoLast(User caller) {
        if (!canUndo()) {
            throw new IllegalStateException("No command to undo");
        }
        if (caller == null || caller.getId() != ownerId) {
            throw new SecurityException("Only the original user can undo this action");
        }
        Command command = undoStack.peek();
        String description = command.description();
        command.undo();
        undoStack.pop();
        recordAction(caller, "Undid: " + description);
    }

    public void clearUndo() {
        undoStack.clear();
    }

    /** Every logged command, newest first. Shown on the admin audit log page. */
    public List<CommandRecord> history() {
        return log.findAll();
    }
}
