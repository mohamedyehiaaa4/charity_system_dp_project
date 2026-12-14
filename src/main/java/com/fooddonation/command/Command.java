package com.fooddonation.command;

/**
 * Command pattern (owner: Ezz). One user action as an object, so CommandInvoker can run it,
 * record it in the audit log and, where it makes sense, undo it.
 */
public interface Command {

    void execute();

    /** One line for the audit log, e.g. "Approved donation #12". */
    String description();

    default boolean isUndoable() {
        return false;
    }

    default void undo() {
        throw new UnsupportedOperationException(description() + " can't be undone");
    }
}
