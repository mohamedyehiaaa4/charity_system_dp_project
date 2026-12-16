package com.fooddonation.proxy;

import com.fooddonation.model.user.Role;
import com.fooddonation.model.user.User;
import com.fooddonation.service.UserAdministration;

import java.util.List;

/**
 * Proxy pattern, protection proxy (owner: Jana). Only an active ADMIN may get through.
 * Every call checks the caller's role and active flag, then passes the call on to the real userAdminService.
 * The real service does no role checks of its own.
 */
public class AdminServiceProxy implements UserAdministration {
    private final UserAdministration real;

    public AdminServiceProxy(UserAdministration real) {
        this.real = real;
    }

    @Override
    public List<User> getAllUsers(User caller) {
        requireActiveAdmin(caller);
        return real.getAllUsers(caller);
    }

    @Override
    public User createUser(User caller, User user) {
        requireActiveAdmin(caller);
        return real.createUser(caller, user);
    }

    @Override
    public void updateUser(User caller, User user) {
        requireActiveAdmin(caller);
        real.updateUser(caller, user);
    }

    @Override
    public void setActive(User caller, long userId, boolean active) {
        requireActiveAdmin(caller);
        real.setActive(caller, userId, active);
    }

    @Override
    public void changeRole(User caller, long userId, Role role) {
        requireActiveAdmin(caller);
        real.changeRole(caller, userId, role);
    }

    // Protection proxy
    private void requireActiveAdmin(User caller) {
        if (caller == null) {
            throw new SecurityException("You must be signed in");
        } 
        if (!caller.isActive()) {
            throw new SecurityException("Your account is deactivated");
        }
        if (caller.getRole() != Role.ADMIN) {
            throw new SecurityException("Only an administrator can manage users");
        }
    }
}
