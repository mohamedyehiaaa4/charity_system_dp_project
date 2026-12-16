package com.fooddonation.persistence;

import com.fooddonation.model.user.Admin;
import com.fooddonation.model.user.Coordinator;
import com.fooddonation.model.user.Donor;
import com.fooddonation.model.user.DonorType;
import com.fooddonation.model.user.Role;
import com.fooddonation.model.user.User;
import com.fooddonation.model.user.Volunteer;
import com.fooddonation.notification.ChannelType;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserRepository {
    private final DatabaseConnection db;

    public UserRepository(DatabaseConnection db) {
        this.db = db;
    }

    public User save(User user) {
        String sql = "INSERT INTO users (name, email, phone, address, role, donor_type, preferred_channel, active) "
        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        synchronized (db) {
            try (PreparedStatement statement = db.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                statement.setString(1, user.getName());
                statement.setString(2, user.getEmail());
                statement.setString(3, user.getPhone());
                statement.setString(4, user.getAddress());
                statement.setString(5, user.getRole().name());
                statement.setString(6, donorTypeName(user));
                statement.setString(7, user.getPreferredChannel().name());
                statement.setInt(8, user.isActive() ? 1 : 0);
                statement.executeUpdate();

                try (ResultSet keys = statement.getGeneratedKeys()) {
                    keys.next();
                    user.setId(keys.getLong(1));
                }
                return user;   
            } catch (SQLException e) {
                throw new IllegalStateException("Could not save user " + user.getEmail(), e);
            }
        }
    }

    public Optional<User> findById(long id) {
        synchronized (db) {
            try (PreparedStatement statement = db.getConnection().prepareStatement("SELECT * FROM users WHERE id = ?")) {
                statement.setLong(1, id);
                try (ResultSet row = statement.executeQuery()) {
                    return row.next() ? Optional.of(toUser(row)) : Optional.empty();
                }
            } catch (SQLException e) {
                throw new IllegalStateException("Could not load user " + id, e);
            }
        }
    }

    public Optional<User> findByEmail(String email) {
        synchronized (db) {
            try (PreparedStatement statement = db.getConnection().prepareStatement("SELECT * FROM users WHERE email = ?")) {
                statement.setString(1, email);
                try (ResultSet row = statement.executeQuery()) {
                    return row.next() ? Optional.of(toUser(row)) : Optional.empty();
                }
            } catch (SQLException e) {
                throw new IllegalStateException("Could not load user " + email, e);
            }
        }
    }

    public void update(User user) {
        String sql = "UPDATE users SET name = ?, email = ?, phone = ?, address = ?, donor_type = ?, "
        + "preferred_channel = ?, active = ? WHERE id = ?";

        synchronized (db) {
            try (PreparedStatement statement = db.getConnection().prepareStatement(sql)) {
                statement.setString(1, user.getName());
                statement.setString(2, user.getEmail());
                statement.setString(3, user.getPhone());
                statement.setString(4, user.getAddress());
                statement.setString(5, donorTypeName(user));
                statement.setString(6, user.getPreferredChannel().name());
                statement.setInt(7, user.isActive() ? 1 : 0);
                statement.setLong(8, user.getId());
                statement.executeUpdate();
            } catch (SQLException e) {
                throw new IllegalStateException("Could not update user " + user.getId(), e);
            }
        }
    }

    public List<User> findAll() {
        String sql = "SELECT * FROM users ORDER BY role, name";
        synchronized (db) {
            try (PreparedStatement statement = db.getConnection()
            .prepareStatement(sql);
              ResultSet row = statement.executeQuery()) {
                List<User> result = new ArrayList<>();
                while (row.next()) {
                    result.add(toUser(row));
                }
                return result;
            } catch (SQLException e) {
                throw new IllegalStateException("Could not load users", e);
            }
        }
    }

    public void updateRole(long userId, Role role, DonorType donorType) {
        String sql = "UPDATE users SET role = ?, donor_type = ? WHERE id = ?";
        synchronized (db) {
            try (PreparedStatement statement = db.getConnection().prepareStatement(sql)) {
                statement.setString(1, role.name());
                statement.setString(2, role == Role.DONOR ? donorType.name() : null);
                statement.setLong(3, userId);
                statement.executeUpdate();

            } catch (SQLException e) {
                throw new IllegalStateException("Could not change the role of user" + userId, e);
            }
        }
    }

    private String donorTypeName(User user) {
        return user instanceof Donor donor ? donor.getDonorType().name() : null;
    }

    private User toUser(ResultSet row) throws SQLException {
        User user = switch (Role.valueOf(row.getString("role"))) {
            case COORDINATOR -> new Coordinator();
            case ADMIN -> new Admin();
            // skills and availability live in volunteer_profiles; VolunteerRepository loads them
            case VOLUNTEER -> new Volunteer();
            case DONOR -> {
                Donor donor = new Donor();
                donor.setDonorType(DonorType.valueOf(row.getString("donor_type")));
                yield donor;
            }
        };
        user.setId(row.getLong("id"));
        user.setName(row.getString("name"));
        user.setEmail(row.getString("email"));
        user.setPhone(row.getString("phone"));
        user.setAddress(row.getString("address"));
        user.setPreferredChannel(ChannelType.valueOf(row.getString("preferred_channel")));
        user.setActive(row.getInt("active") == 1);

        return user;
    }

    public Optional<String> findPasswordHash(long userId) {
    String sql = "SELECT password_hash FROM users WHERE id = ?";
    synchronized (db) {
        try (PreparedStatement statement = db.getConnection().prepareStatement(sql)) {
            statement.setLong(1, userId);
            try (ResultSet row = statement.executeQuery()) {
                return row.next() ? Optional.ofNullable(row.getString("password_hash")) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not read the password of user " + userId, e);
        }
    }
}

    public void updatePasswordHash(long userId, String hash) {
        String sql = "UPDATE users SET password_hash = ? WHERE id = ?";
        synchronized (db) {
            try (PreparedStatement statement = db.getConnection().prepareStatement(sql)) {
                statement.setString(1, hash);
                statement.setLong(2, userId);
                statement.executeUpdate();
            } catch (SQLException e) {
                throw new IllegalStateException("Could not save the password of user " + userId, e);
            }
        }
    }
}
