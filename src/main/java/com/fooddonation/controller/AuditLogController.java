package com.fooddonation.controller;

import com.fooddonation.command.CommandInvoker;

/** Audit log page (Command history · Owner: Jana (uses Ezz's CommandInvoker)). Placeholder until the screen is built. */
public class AuditLogController implements Refreshable {
    private final CommandInvoker commands;
    private final Session session;

    public AuditLogController(CommandInvoker commands, Session session) {
        this.commands = commands;
        this.session = session;
    }

    @Override
    public void refresh() {
        // TODO Phase 2 (Jana): load the page's data
    }
}
