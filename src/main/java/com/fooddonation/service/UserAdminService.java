package com.fooddonation.service;

import com.fooddonation.model.user.Role;
import com.fooddonation.model.user.User;
import com.fooddonation.persistence.UserRepository;

import java.util.List;

/** ADM-1 (owner: Jana). The real subject behind AdminServiceProxy; it doesn't check roles itself. */
public class UserAdminService implements UserAdministration {
    private final UserRepository users;

    public UserAdminService(UserRepository users) {
        this.users = users;
    }

    @Override
    public List<User> getAllUsers(User caller) {
        throw new UnsupportedOperationException("TODO Phase 2 (Jana)");
    }

    @Override
    public User createUser(User caller, User user) {
        throw new UnsupportedOperationException("TODO Phase 2 (Jana)");
    }

    @Override
    public void updateUser(User caller, User user) {
        throw new UnsupportedOperationException("TODO Phase 2 (Jana)");
    }

    @Override
    public void setActive(User caller, long userId, boolean active) {
        throw new UnsupportedOperationException("TODO Phase 2 (Jana)");
    }

    @Override
    public void changeRole(User caller, long userId, Role role) {
        throw new UnsupportedOperationException("TODO Phase 2 (Jana)");
    }
}
