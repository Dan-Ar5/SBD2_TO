package com.library.auth.repository.password;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

import com.library.common.db.DBConnection;
import com.library.common.exception.DataAccessException;

public class PasswordResetTokenRepository implements IPasswordResetTokenRepository {

    private static final String SQL_INSERT = "INSERT INTO password_reset_tokens (user_id, token, expires_at, used) VALUES (?, ?, ?, 0)";
    private static final String SQL_FIND_VALID = "SELECT user_id FROM password_reset_tokens WHERE token = ? AND expires_at > ? AND used = 0 LIMIT 1";
    private static final String SQL_MARK_USED = "UPDATE password_reset_tokens SET used = 1 WHERE token = ?";

    @Override
    public void saveToken(long userId, String token, long expiresAtMs) {
        try (Connection c = DBConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(SQL_INSERT)) {

            ps.setLong(1, userId);
            ps.setString(2, token);
            ps.setTimestamp(3, new Timestamp(expiresAtMs));

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new DataAccessException("Error guardando token de reset", e);
        }
    }

    @Override
    public Long findUserIdIfValid(String token) {
        try (Connection c = DBConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(SQL_FIND_VALID)) {

            ps.setString(1, token);
            ps.setTimestamp(2, new Timestamp(System.currentTimeMillis()));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong("user_id");
                }
                return null;
            }

        } catch (SQLException e) {
            throw new DataAccessException("Error validando token de reset", e);
        }
    }

    @Override
    public void markUsed(String token) {
        try (Connection c = DBConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(SQL_MARK_USED)) {

            ps.setString(1, token);
            int rows = ps.executeUpdate();

            if (rows == 0) {
                System.err.println("Advertencia: Se intentó marcar como usado un token inexistente: " + token);
            }

        } catch (SQLException e) {
            throw new DataAccessException("Error marcando token como usado", e);
        }
    }
}