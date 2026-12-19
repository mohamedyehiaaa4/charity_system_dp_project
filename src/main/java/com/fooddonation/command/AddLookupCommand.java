package com.fooddonation.command;

import com.fooddonation.model.lookup.LookupType;
import com.fooddonation.model.user.User;
import com.fooddonation.service.LookupService;

/** DON-7: Adds a lookup entry. Undo deletes it. (owner: Ezz) */
public class AddLookupCommand implements Command {
    private Long createdId;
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
        if (createdId != null) {
            throw new IllegalStateException("Entry already added");
        }
        createdId = lookups.create(caller, type, name).getId();
    }

    @Override
    public String description() {
        return "Added " + type + " '" + name.trim() + "'";
    }

    @Override
    public boolean isUndoable() {
        return true;
    }

    @Override
    public void undo() {
        if (createdId == null) {
            throw new IllegalStateException("No addition to undo");
        }
        lookups.delete(caller, type, createdId);
        createdId = null;
    }
}
