package com.fooddonation.service;

import com.fooddonation.model.user.Donor;
import com.fooddonation.model.user.DonorType;
import com.fooddonation.model.user.Role;
import com.fooddonation.model.user.User;
import com.fooddonation.notification.ChannelType;
import com.fooddonation.persistence.UserRepository;

import java.util.List;
import java.util.Locale;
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
        String email = cleanEmail(user.getEmail());
        if (users.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("Email is already registered: " + email);
        }

        check(user);
        user.setName(user.getName().trim());
        user.setEmail(email);
        user.setActive(true);
        return users.save(user);
    }

    @Override
    public void updateUser(User caller, User user) {
        User stored = find(user.getId());
        String email = cleanEmail(user.getEmail());
        Optional<User> owner = users.findByEmail(email);
        if (owner.isPresent() && owner.get().getId() != user.getId()) {
            throw new IllegalArgumentException("Email is already registered: " + email);
        }

        check(user);
        user.setName(user.getName().trim());
        user.setEmail(email);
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
        requireText(user.getName(), "Name");
        if (user.getPreferredChannel() == null) {
            throw new IllegalArgumentException("Notification channel is required");
        }
        if (user.getPreferredChannel() == ChannelType.SMS && (user.getPhone() == null || user.getPhone().isBlank())) {
            throw new IllegalArgumentException("Add a phone number to receive SMS");
        }
        if (user instanceof Donor donor) {
            requireText(donor.getPhone(), "Phone");
            requireText(donor.getAddress(), "Address");
            if (donor.getDonorType() == null) {
                throw new IllegalArgumentException("Donor type is required");
            }
        }
    }

    private void requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " is required");
        }
    }

    private String cleanEmail(String email) {
        requireText(email, "Email");
        String clean = email.trim().toLowerCase(Locale.ROOT);
        if (!clean.matches("[^@\\s]+@[^@\\s]+")) {
            throw new IllegalArgumentException("Email is not valid " + email);
        }
        return clean;
    }
}
