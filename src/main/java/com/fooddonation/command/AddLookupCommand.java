package com.fooddonation.command;

import com.fooddonation.model.lookup.LookupType;
import com.fooddonation.model.user.User;
import com.fooddonation.service.LookupService;

/** DON-7: Adds a lookup entry. Undo deletes it. (owner: Ezz) */
public class AddLookupCommand implements Command {
    private final LookupService lookups;
    private final User caller;
    private final LookupType type;
    private final String name;

    public AddLookupCommand(LookupService lookups, User caller, LookupType type, String name) {
        this.lookups = lookups;
        this.caller = caller;
        this.type = type;
        this.name = name;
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
