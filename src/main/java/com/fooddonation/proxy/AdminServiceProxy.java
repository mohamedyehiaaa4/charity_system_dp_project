package com.fooddonation.proxy;

import com.fooddonation.model.user.Role;
import com.fooddonation.model.user.User;
import com.fooddonation.service.UserAdministration;

import java.util.List;

/**
 * Proxy pattern, protection proxy (owner: Jana). Only an active ADMIN may get through.
 * For now every method only passes the call on.
 */
public class AdminServiceProxy implements UserAdministration {
    private final UserAdministration real;

    public AdminServiceProxy(UserAdministration real) {
        this.real = real;
    }

    @Override
    public List<User> getAllUsers(User caller) {
        return real.getAllUsers(caller);
    }

    @Override
    public User createUser(User caller, User user) {
        return real.createUser(caller, user);
    }

    @Override
    public void updateUser(User caller, User user) {
        real.updateUser(caller, user);
    }

    @Override
    public void setActive(User caller, long userId, boolean active) {
        real.setActive(caller, userId, active);
    }

    @Override
    public void changeRole(User caller, long userId, Role role) {
        real.changeRole(caller, userId, role);
    }
}
