package com.library.usres.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.library.common.db.DBConnection;

import com.library.usres.model.User;
import com.library.usres.model.Role;

public class UserRepository {

    public boolean existsByEmail(String email) {
        String query = "SELECT user_id FROM users WHERE email = ? LIMIT 1";
        Connection con = DBConnection.getConnection();
        try (PreparedStatement ps = con.prepareStatement(query)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error comprobando email", e);
        }
    }

    public boolean existsByDni(String dni) {
        String query = "SELECT user_id FROM users WHERE dni = ? LIMIT 1";
        Connection con = DBConnection.getConnection();
        try (PreparedStatement ps = con.prepareStatement(query)) {
            ps.setString(1, dni);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error comprobando DNI", e);
        }
    }

    public boolean existsById(long userId) {
        String query = "SELECT user_id FROM users WHERE user_id = ? LIMIT 1";
        Connection con = DBConnection.getConnection();
        try (PreparedStatement ps = con.prepareStatement(query)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error comprobando ID de usuario", e);
        }
    }

    public void save(User u) {
        String query = "INSERT INTO users (first_name, last_name, dni, email, password, role_id, profile_image, enabled, suspended, accepted_terms, email_recommendations) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Connection con = DBConnection.getConnection();
        try (PreparedStatement ps = con.prepareStatement(query, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getFirstName());
            ps.setString(2, u.getLastName());
            ps.setString(3, u.getDni());
            ps.setString(4, u.getEmail());
            ps.setString(5, u.getPassword());
            ps.setLong(6, u.getRoleId());
            ps.setString(7, u.getProfileImage());
            ps.setBoolean(8, u.isEnabled());
            ps.setBoolean(9, u.isSuspended());
            ps.setBoolean(10, u.isAcceptedTerms());
            ps.setBoolean(11, u.isEmailRecommendations());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    u.setUserId(rs.getLong(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error guardando usuario", e);
        }
    }

    public User findByEmail(String email) {
        String query = "SELECT * FROM users WHERE email = ? LIMIT 1";
        Connection con = DBConnection.getConnection();
        try (PreparedStatement ps = con.prepareStatement(query)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next())
                    return null;
                return map(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error buscando usuario por email", e);
        }
    }

    public User findById(long userId) {
        String query = "SELECT * FROM users WHERE user_id = ? LIMIT 1";
        Connection con = DBConnection.getConnection();
        try (PreparedStatement ps = con.prepareStatement(query)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next())
                    return null;
                return map(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error buscando usuario por ID", e);
        }
    }

    public Role findRoleNameById(long roleId) {
        String query = "SELECT name FROM roles WHERE role_id = ? LIMIT 1";
        Connection con = DBConnection.getConnection();
        try (PreparedStatement ps = con.prepareStatement(query)) {
            ps.setLong(1, roleId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next())
                    return null;

                Role role = new Role();
                role.setRoleID(roleId);
                role.setName(rs.getString("name"));
                return role;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error buscando nombre de rol por ID", e);
        }
    }

    public void update(User u) {
        String query = "UPDATE users SET first_name = ?, last_name = ?, dni = ?, email = ?, password = ?, role_id = ?, profile_image = ?, enabled = ?, suspended = ?, accepted_terms = ?, email_recommendations = ? WHERE user_id = ?";
        Connection con = DBConnection.getConnection();
        try (PreparedStatement ps = con.prepareStatement(query)) {
            ps.setString(1, u.getFirstName());
            ps.setString(2, u.getLastName());
            ps.setString(3, u.getDni());
            ps.setString(4, u.getEmail());
            ps.setString(5, u.getPassword());
            ps.setLong(6, u.getRoleId());
            ps.setString(7, u.getProfileImage());
            ps.setBoolean(8, u.isEnabled());
            ps.setBoolean(9, u.isSuspended());
            ps.setBoolean(10, u.isAcceptedTerms());
            ps.setBoolean(11, u.isEmailRecommendations());
            ps.setLong(12, u.getUserId());

            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error actualizando usuario", e);
        }
    }

    private User map(ResultSet rs) throws SQLException {
        User u = new User();
        u.setUserId(rs.getLong("user_id"));
        u.setFirstName(rs.getString("first_name"));
        u.setLastName(rs.getString("last_name"));
        u.setDni(rs.getString("dni"));
        u.setEmail(rs.getString("email"));
        u.setPassword(rs.getString("password"));
        u.setRoleId(rs.getLong("role_id"));
        u.setProfileImage(rs.getString("profile_image"));
        u.setEnabled(rs.getBoolean("enabled"));
        u.setSuspended(rs.getBoolean("suspended"));
        u.setAcceptedTerms(rs.getBoolean("accepted_terms"));
        u.setEmailRecommendations(rs.getBoolean("email_recommendations"));
        return u;
    }
}
