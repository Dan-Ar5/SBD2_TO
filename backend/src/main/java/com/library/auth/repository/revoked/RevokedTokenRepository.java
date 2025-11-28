package com.library.auth.repository.revoked;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

import com.library.common.db.DBConnection;
import com.library.common.exception.DataAccessException;

public class RevokedTokenRepository implements IRevokedTokenRepository {
    private static final String SQL_INSERT = "INSERT INTO revoked_tokens (token, user_id, revoked_at) VALUES (?, ?, ?)";
    private static final String SQL_CHECK_REVOKED = "SELECT 1 FROM revoked_tokens WHERE token = ? LIMIT 1";

    @Override
    public void revoke(String token, long userId) {
        try (Connection c = DBConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(SQL_INSERT)) {

            ps.setString(1, token);
            ps.setLong(2, userId);
            ps.setTimestamp(3, new Timestamp(System.currentTimeMillis()));

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new DataAccessException("Error revocando el token (Logout)", e);
        }
    }

    @Override
    public boolean isRevoked(String token) {
        try (Connection c = DBConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(SQL_CHECK_REVOKED)) {

            ps.setString(1, token);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            throw new DataAccessException("Error verificando estado del token", e);
        }
    }
}