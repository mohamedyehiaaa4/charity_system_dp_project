package com.fooddonation.command;

import com.fooddonation.model.lookup.LookupType;
import com.fooddonation.model.user.User;
import com.fooddonation.service.LookupService;

/** DON-7: Renames a lookup entry. Undo puts the old name back. (owner: Ezz) */
public class RenameLookupCommand implements Command {
    private String previousName;
    private final LookupService lookups;
    private final User caller;
    private final LookupType type;
    private final long id;
    private final String newName;

    public RenameLookupCommand(LookupService lookups, User caller, LookupType type, long id, String newName) {
        this.lookups = lookups;
        this.caller = caller;
        this.type = type;
        this.id = id;
        this.newName = newName;
    }

    @Override
    public void execute() {
        if (previousName != null) {
            throw new IllegalStateException("Entry already renamed");
        }
        String original = lookups.getAll(type).stream()
                .filter(entry -> entry.getId() == id)
                .findFirst().orElseThrow(() -> new IllegalArgumentException("Entry not found: " + id))
                .getName();
        lookups.rename(caller, type, id, newName);
        previousName = original;
    }

    @Override
    public String description() {
        return "Renamed " + type + " #" + id + " to '" + newName.trim() + "'";
    }

    @Override
    public boolean isUndoable() {
        return true;
    }

    @Override
    public void undo() {
        if (previousName == null) {
            throw new IllegalStateException("No rename to undo");
        }
        lookups.rename(caller, type, id, previousName);
        previousName = null;
    }
}
