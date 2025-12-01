package com.library.loans.repository;

import com.library.loans.model.Suspension;
import com.library.common.db.DBConnection;
import com.library.common.exception.DataAccessException;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.Optional;

public class SuspensionRepository implements ISuspensionRepository {

    private final Connection connection;

    public SuspensionRepository() throws SQLException {
        this.connection = DBConnection.getConnection();
    }

    @Override
    public Optional<Suspension> getActiveSuspensionByUserId(long userId) {
        String sql = "SELECT * FROM suspensions WHERE user_id = ? AND is_active = TRUE LIMIT 1";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Suspension suspension = extractSuspension(rs);
                    return Optional.of(suspension);
                }
            }

        } catch (SQLException e) {
            throw new DataAccessException("Error al obtener suspensión activa", e);
        }

        return Optional.empty();
    }

    @Override
    public boolean insertSuspension(long userId, long adminId, String reason,
                                    LocalDateTime startDate, LocalDateTime endDate,
                                    boolean isActive) {

        String sql = "INSERT INTO suspensions (user_id, admin_id, reason, start_date, end_date, is_active) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setLong(1, userId);
            stmt.setLong(2, adminId);
            stmt.setString(3, reason);
            stmt.setTimestamp(4, Timestamp.valueOf(startDate));
            stmt.setTimestamp(5, Timestamp.valueOf(endDate));
            stmt.setBoolean(6, isActive);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DataAccessException("Error al insertar suspensión", e);
        }
    }

    /**
     * Convierte un ResultSet en un objeto Suspension
     */
    private Suspension extractSuspension(ResultSet rs) throws SQLException {
        Suspension suspension = new Suspension();

        suspension.setSuspensionId(rs.getLong("suspension_id"));
        suspension.setUserId(rs.getLong("user_id"));
        suspension.setAdminId(rs.getLong("admin_id"));
        suspension.setReason(rs.getString("reason"));

        Timestamp startTs = rs.getTimestamp("start_date");
        if (startTs != null) suspension.setStartDate(startTs.toLocalDateTime());

        Timestamp endTs = rs.getTimestamp("end_date");
        if (endTs != null) suspension.setEndDate(endTs.toLocalDateTime());

        suspension.setActive(rs.getBoolean("is_active"));

        return suspension;
    }
}
