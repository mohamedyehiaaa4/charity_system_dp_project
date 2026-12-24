package com.fooddonation.service;

import com.fooddonation.model.user.Donor;
import com.fooddonation.model.user.DonorType;
import com.fooddonation.model.user.Role;
import com.fooddonation.model.user.User;
import com.fooddonation.persistence.UserRepository;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** ADM-1 (owner: Jana). The real subject behind AdminServiceProxy; it doesn't check roles itself. */
public class UserAdminService implements UserAdministration {
    /** name@domain.tld, already in lower case. */
    private static final String EMAIL = "[a-z0-9_%+-]+(\\.[a-z0-9_%+-]+)*@([a-z0-9]([a-z0-9-]*[a-z0-9])?\\.)+[a-z]{2,}";
    /** Egyptian mobile number: 010, 011, 012 or 015, then 8 digits. */
    private static final String PHONE = "01[0125][0-9]{8}";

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
        user.setPhone(cleanPhone(user.getPhone()));
        user.setAddress(user.getAddress().trim());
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
        user.setPhone(cleanPhone(user.getPhone()));
        user.setAddress(user.getAddress().trim());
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
        cleanPhone(user.getPhone());
        requireText(user.getAddress(), "Address");
        if (user.getPreferredChannel() == null) {
            throw new IllegalArgumentException("Notification channel is required");
        }
        if (user instanceof Donor donor) {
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
        if (!clean.matches(EMAIL)) {
            throw new IllegalArgumentException("Email must look like name@example.com");
        }
        return clean;
    }

    /** Every user needs a phone. Saved as 01xxxxxxxxx: no spaces or dashes, and +20 or 0020 becomes 0. */
    private String cleanPhone(String phone) {
        requireText(phone, "Phone");
        String clean = phone.replaceAll("[\\s-]", "").replaceFirst("^(\\+20|0020)", "0");
        if (!clean.matches(PHONE)) {
            throw new IllegalArgumentException("Phone must look like 01012345678 or +201012345678");
        }
        return clean;
    }
}
