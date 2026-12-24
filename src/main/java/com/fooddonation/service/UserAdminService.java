package com.fooddonation.service;

import com.fooddonation.model.user.Donor;
import com.fooddonation.model.user.DonorType;
import com.fooddonation.model.user.Role;
import com.fooddonation.model.user.User;
import com.fooddonation.persistence.UserRepository;

import java.util.List;
import java.util.Optional;

/** ADM-1 (owner: Jana). The real subject behind AdminServiceProxy; it doesn't check roles itself. */
public class UserAdminService implements UserAdministration {
    private final UserRepository users;

    public UserAdminService(UserRepository users) {
        this.users = users;
    }

    @Override
    public List<User> getAllUsers(User caller) {
        return users.findAll();
    }

    @Override
    public User createUser(User caller, User user) {
        if (user == null || user.getRole() == null) {
            throw new IllegalArgumentException("User and role are required");
        }
        String email = ContactRules.email(user.getEmail());
        if (users.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("Email is already registered: " + email);
        }

        check(user);
        user.setName(ContactRules.text(user.getName(), "Name"));
        user.setEmail(email);
        user.setPhone(ContactRules.phone(user.getPhone()));
        user.setAddress(ContactRules.text(user.getAddress(), "Address"));
        user.setActive(true);
        return users.save(user);
    }

    @Override
    public void updateUser(User caller, User user) {
        User stored = find(user.getId());
        String email = ContactRules.email(user.getEmail());
        Optional<User> owner = users.findByEmail(email);
        if (owner.isPresent() && owner.get().getId() != user.getId()) {
            throw new IllegalArgumentException("Email is already registered: " + email);
        }

        check(user);
        user.setName(ContactRules.text(user.getName(), "Name"));
        user.setEmail(email);
        user.setPhone(ContactRules.phone(user.getPhone()));
        user.setAddress(ContactRules.text(user.getAddress(), "Address"));
        user.setRole(stored.getRole());
        user.setActive(stored.isActive());
        users.update(user);
    }

    @Override
    public void setActive(User caller, long userId, boolean active) {
        User user = find(userId);
        if (!active && caller != null && caller.getId() == userId) {
            throw new IllegalStateException("You can't deactivate your own account");
        }
        user.setActive(active);
        users.update(user);
    }

    @Override
    public void changeRole(User caller, long userId, Role role) {
        if (role == null) {
            throw new IllegalArgumentException("Role is required");
        }
        User user = find(userId);
        if (caller != null && caller.getId() == userId) {
            throw new IllegalStateException("You can't change your own role");
        }

        if (user.getRole() == role) return;
        users.updateRole(userId, role, DonorType.INDIVIDUAL);
    }

    private User find(long id) {
        return users.findById(id).orElseThrow(() -> new 
            IllegalArgumentException("User not found: " + id));
    }

    private void check(User user) {
        ContactRules.text(user.getName(), "Name");
        ContactRules.phone(user.getPhone());
        ContactRules.text(user.getAddress(), "Address");
        if (user.getPreferredChannel() == null) {
            throw new IllegalArgumentException("Notification channel is required");
        }
        if (user instanceof Donor donor) {
            if (donor.getDonorType() == null) {
                throw new IllegalArgumentException("Donor type is required");
            }
        }
    }
}
