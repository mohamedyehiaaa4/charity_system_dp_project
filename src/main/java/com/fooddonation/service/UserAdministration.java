package com.fooddonation.service;

import com.fooddonation.model.user.Role;
import com.fooddonation.model.user.User;

import java.util.List;

/** ADM-1: user and role management. UserAdminService is the real subject, AdminServiceProxy the proxy. */
public interface UserAdministration {

    List<User> getAllUsers(User caller);

    User createUser(User caller, User user);

    void updateUser(User caller, User user);

    void setActive(User caller, long userId, boolean active);

    void changeRole(User caller, long userId, Role role);
}
