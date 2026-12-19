package com.fooddonation.controller;

import com.fooddonation.model.user.User;

/** Who is signed in. Shared by every controller, so all screens act as the same user. */
public class Session {
    private User user;
    private final Runnable clearUndo;

    public Session() {
        this(() -> {});
    }

    public Session(Runnable clearUndo) {
        this.clearUndo = clearUndo;
    }

    public User getUser() {
        if (user == null) {
            throw new IllegalStateException("Nobody is signed in");
        }
        return user;
    }

    public void signIn(User user) {
        clearUndo.run();
        this.user = user;
    }

    public void signOut() {
        clearUndo.run();
        user = null;
    }
}
