package com.fooddonation.service;

import com.fooddonation.model.user.Donor;
import com.fooddonation.model.user.DonorType;
import com.fooddonation.model.user.User;
import com.fooddonation.model.user.Volunteer;
import com.fooddonation.notification.ChannelType;
import com.fooddonation.persistence.UserRepository;

import java.util.Locale;
import java.util.Optional;

public class AuthService {
    private final UserRepository users;
    private static final String WRONG_LOGIN = "Wrong email or password";

    public AuthService(UserRepository users) {
        this.users = users;
    }

    public Donor register(String name, String email, String password, String phone, String address, DonorType type,
                          ChannelType channel) {
        requireText(name, "Name");
        requirePassword(password);
        requireText(phone, "Phone");
        requireText(address, "Address");

        if (type == null) {
            throw new IllegalArgumentException("Donor type is required");
        }
        if (channel == null) {
            throw new IllegalArgumentException("Notification channel is required");
        }

        String cleanEmail = cleanEmail(email);
        if (users.findByEmail(cleanEmail).isPresent()) {
            throw new IllegalArgumentException("Email is already registered: " + cleanEmail);
        }

        Donor donor = (Donor) users.save(new Donor(name.trim(), cleanEmail, phone.trim(), address.trim(), type, channel));
        users.updatePasswordHash(donor.getId(), PasswordHasher.hash(password));
        return donor;
    }

    /** VOL-1: a volunteer signs up with the same details, and the same rules, as on the admin's Users page. */
    public Volunteer registerVolunteer(String name, String email, String password, String phone, String address,
                                       ChannelType channel) {
        String cleanName = ContactRules.text(name, "Name");
        String cleanEmail = ContactRules.email(email);
        requirePassword(password);
        String cleanPhone = ContactRules.phone(phone);
        String cleanAddress = ContactRules.text(address, "Address");
        if (channel == null) {
            throw new IllegalArgumentException("Notification channel is required");
        }
        if (users.findByEmail(cleanEmail).isPresent()) {
            throw new IllegalArgumentException("Email is already registered: " + cleanEmail);
        }

        Volunteer volunteer = (Volunteer) users.save(
                new Volunteer(cleanName, cleanEmail, cleanPhone, cleanAddress, channel));
        users.updatePasswordHash(volunteer.getId(), PasswordHasher.hash(password));
        return volunteer;
    }

    public User login(String email, String password) {
        if (email == null || email.isBlank() || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Enter your email and password");
        }
        User user = users.findByEmail(email.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new IllegalArgumentException(WRONG_LOGIN));
        if (!user.isActive()) {
            throw new IllegalStateException("This account is deactivated. Contact an administrator.");
        }
        Optional<String> hash = users.findPasswordHash(user.getId());
        if (hash.isEmpty()) {
            // seeded, Phase 1 or admin-created account: the first sign-in sets the password
            requirePassword(password);
            users.updatePasswordHash(user.getId(), PasswordHasher.hash(password));
        } else if (!PasswordHasher.matches(password, hash.get())) {
            throw new IllegalArgumentException(WRONG_LOGIN);
        }
        return user;
    }

    public void updateProfile(User user) {
        User stored = users.findById(user.getId())
        .orElseThrow(() -> new IllegalArgumentException("User not found: " + user.getId()));

        requireText(user.getName(), "Name");
        String cleanEmail = cleanEmail(user.getEmail());
        Optional<User> emailOwner = users.findByEmail(cleanEmail);
        if (emailOwner.isPresent() && emailOwner.get().getId() != user.getId()) {
            throw new IllegalArgumentException("Email is already registered: " + cleanEmail);
        }
        if (user.getPreferredChannel() == ChannelType.SMS
                && (user.getPhone() == null || user.getPhone().isBlank())) {
            throw new IllegalArgumentException("Add a phone number to receive SMS");
        }
        if (user instanceof Donor donor) {
            requireText(donor.getPhone(), "Phone");
            requireText(donor.getAddress(), "Address");
            if (donor.getDonorType() == null) {
                throw new IllegalArgumentException("Donor type is required");
            }
        }

        user.setName(user.getName().trim());
        user.setEmail(cleanEmail);
        user.setRole(stored.getRole());
        if (user.getPreferredChannel() == null) {
            user.setPreferredChannel(stored.getPreferredChannel());
        }
        users.update(user);
    }

    public void changePassword(User user, String current, String next) {
        Optional<String> hash = users.findPasswordHash(user.getId());
        if (hash.isPresent() && !PasswordHasher.matches(current == null ? "" : current, hash.get())) {
            throw new IllegalArgumentException("Current password is wrong");
        }
        requirePassword(next);
        users.updatePasswordHash(user.getId(), PasswordHasher.hash(next));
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
            throw new IllegalArgumentException("Email is not valid: " + email);
        }
        return clean;
    }

    private void requirePassword(String password) {
        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException("Password must be at least 8 characters");
        }
    }
}
