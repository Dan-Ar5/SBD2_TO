package com.library.auth.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

import com.library.common.db.DBConnection;

public class ActivationTokenRepository {

    public void saveToken(long userId, String token, long expiresAtMs) {
        String sql = "INSERT INTO activation_tokens (user_id, token, expires_at) VALUES (?, ?, ?)";
        Connection c = DBConnection.getConnection();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setString(2, token);
            ps.setTimestamp(3, new Timestamp(expiresAtMs));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error guardando el token de activación", e);
        }
    }

    public boolean existsValid(String token) {
        String sql = "SELECT 1 FROM activation_tokens WHERE token = ? AND expires_at > NOW() LIMIT 1";
        Connection c = DBConnection.getConnection();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, token);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error verificando el token de activación", e);
        }
    }

    public void deleteByUserId(long userId) {
        String sql = "DELETE FROM activation_tokens WHERE user_id = ?";
        Connection c = DBConnection.getConnection();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error eliminando el token de activación", e);
        }
    }
}