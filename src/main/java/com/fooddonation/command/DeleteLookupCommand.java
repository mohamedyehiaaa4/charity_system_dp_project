package com.fooddonation.command;

import com.fooddonation.model.lookup.LookupType;
import com.fooddonation.model.user.User;
import com.fooddonation.service.LookupService;

/** DON-7: Deletes a lookup entry. Undo creates it again. (owner: Ezz) */
public class DeleteLookupCommand implements Command {
    private final LookupService lookups;
    private final User caller;
    private final LookupType type;
    private final long id;

    public DeleteLookupCommand(LookupService lookups, User caller, LookupType type, long id) {
        this.lookups = lookups;
        this.caller = caller;
        this.type = type;
        this.id = id;
    }

    @Override
    public void execute() {
        throw new UnsupportedOperationException("TODO Phase 2 (Ezz)");
    }

    @Override
    public String description() {
        throw new UnsupportedOperationException("TODO Phase 2 (Ezz)");
    }

    @Override
    public boolean isUndoable() {
        return true;
    }

    @Override
    public void undo() {
        throw new UnsupportedOperationException("TODO Phase 2 (Ezz)");
    }
}
