package com.fooddonation.command;

import com.fooddonation.model.lookup.LookupType;
import com.fooddonation.model.user.User;
import com.fooddonation.service.LookupService;

/** DON-7: Deletes a lookup entry. Undo creates it again. (owner: Ezz) */
public class DeleteLookupCommand implements Command {
    private String deletedName;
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
        if (deletedName != null) {
            throw new IllegalStateException("Entry already deleted");
        }
        deletedName = lookups.deleteAndReturnName(caller, type, id);
    }

    @Override
    public String description() {
        return "Deleted " + type + " #" + id;
    }

    @Override
    public boolean isUndoable() {
        return true;
    }

    @Override
    public void undo() {
        if (deletedName == null) {
            throw new IllegalStateException("No deletion to undo");
        }
        lookups.restore(caller, type, id, deletedName);
        deletedName = null;
    }
}
