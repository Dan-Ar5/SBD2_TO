package com.library.auth.repository.activation;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

import com.library.common.db.DBConnection;
import com.library.common.exception.DataAccessException;

public class ActivationTokenRepository implements IActivationTokenRepository {
    private static final String SQL_INSERT = "INSERT INTO activation_tokens (user_id, token, expires_at) VALUES (?, ?, ?)";
    private static final String SQL_CHECK_VALID = "SELECT 1 FROM activation_tokens WHERE token = ? AND expires_at > ? LIMIT 1";
    private static final String SQL_DELETE_BY_USER = "DELETE FROM activation_tokens WHERE user_id = ?";

    @Override
    public void saveToken(long userId, String token, long expiresAtMs) {
        try (Connection c = DBConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(SQL_INSERT)) {

            ps.setLong(1, userId);
            ps.setString(2, token);
            ps.setTimestamp(3, new Timestamp(expiresAtMs));

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new DataAccessException("Error guardando el token de activación", e);
        }
    }

    @Override
    public boolean existsValid(String token) {
        try (Connection c = DBConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(SQL_CHECK_VALID)) {

            ps.setString(1, token);
            ps.setTimestamp(2, new Timestamp(System.currentTimeMillis()));

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            throw new DataAccessException("Error verificando el token de activación", e);
        }
    }

    @Override
    public void deleteByUserId(long userId) {
        try (Connection c = DBConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(SQL_DELETE_BY_USER)) {

            ps.setLong(1, userId);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new DataAccessException("Error eliminando el token de activación", e);
        }
    }
}