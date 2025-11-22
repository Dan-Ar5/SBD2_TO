package com.library.auth.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

import com.library.common.db.DBConnection;

public class PasswordResetTokenRepository {

    public void saveToken(long userId, String token, long expiresAtMs) {
        String sql = "INSERT INTO password_reset_tokens (user_id, token, expires_at, used) VALUES (?, ?, ?, 0)";
        Connection c = DBConnection.getConnection();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setString(2, token);
            ps.setTimestamp(3, new Timestamp(expiresAtMs));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error guardando el token de restablecimiento de contraseña", e);
        }
    }

    public Long findUserIdIfValid(String token) {
        String sql = "SELECT user_id FROM password_reset_tokens WHERE token = ? AND expires_at > NOW() AND used = 0 LIMIT 1";
        Connection c = DBConnection.getConnection();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, token);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return rs.getLong("user_id");
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error verificando el token de restablecimiento de contraseña", e);
        }
    }

    public void markUsed(String token) {
        String sql = "UPDATE password_reset_tokens SET used = 1 WHERE token = ?";
        Connection c = DBConnection.getConnection();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, token);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error marcando el token de restablecimiento de contraseña como usado", e);
        }
    }
}