package com.library.auth.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.library.common.db.DBConnection;

public class RevokedTokenRepository {

    public void revoke(String token, long userId) {
        String sql = "INSERT INTO revoked_tokens (token, user_id, revoked_at) VALUES (?, ?, NOW())";
        Connection c = DBConnection.getConnection();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, token);
            ps.setLong(2, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("No se pudo revocar el token", e);
        }
    }

    public boolean isRevoked(String token) {
        String sql = "SELECT 1 FROM revoked_tokens WHERE token = ? LIMIT 1";
        Connection c = DBConnection.getConnection();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, token);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("No se pudo verificar el token revocado", e);
        }
    }
}
