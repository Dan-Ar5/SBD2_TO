package com.library.users.repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import com.library.common.db.DBConnection;
import com.library.common.exception.DataAccessException;
import com.library.users.dto.SuspensionDTO;
import com.library.users.model.Suspension;

public class SuspensionRepository implements ISuspensionRepository {

    private static final String INSERT = "INSERT INTO suspensions (user_id, admin_id, reason, start_date, is_active) VALUES (?, ?, ?, ?, ?)";
    private static final String FIND_DTO_BY_USER = "SELECT reason, start_date, end_date, is_active FROM suspensions WHERE user_id = ? ORDER BY start_date DESC";
    private static final String FIND_BY_ID = "SELECT * FROM suspensions WHERE suspension_id = ?";

    @Override
    public void save(Suspension entity) {
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, entity.getUserId());
            ps.setLong(2, entity.getAdminId());
            ps.setString(3, entity.getReason());
            Timestamp startDate = entity.getStartDate() != null ? Timestamp.valueOf(entity.getStartDate())
                    : new Timestamp(System.currentTimeMillis());
            ps.setTimestamp(4, startDate);
            ps.setBoolean(5, entity.isActive());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    entity.setSuspensionId(rs.getLong(1));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error registrando suspensión", e);
        }
    }

    @Override
    public void save(long userId, long adminId, String reason) {
        Suspension suspension = new Suspension();
        suspension.setUserId(userId);
        suspension.setAdminId(adminId);
        suspension.setReason(reason);
        suspension.setStartDate(java.time.LocalDateTime.now());
        suspension.setActive(true);

        save(suspension);
    }

    @Override
    public List<SuspensionDTO> findByUserId(long userId) {
        List<SuspensionDTO> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(FIND_DTO_BY_USER)) {

            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    SuspensionDTO dto = new SuspensionDTO();
                    dto.reason = rs.getString("reason");
                    dto.startDate = String.valueOf(rs.getTimestamp("start_date"));
                    Timestamp endTs = rs.getTimestamp("end_date");
                    dto.endDate = endTs != null ? String.valueOf(endTs) : null;
                    dto.isActive = rs.getBoolean("is_active");
                    list.add(dto);
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error obteniendo historial de suspensiones", e);
        }
        return list;
    }

    @Override
    public Suspension findById(Long id) {
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(FIND_BY_ID)) {

            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Suspension s = new Suspension();
                    s.setSuspensionId(rs.getLong("suspension_id"));
                    s.setUserId(rs.getLong("user_id"));
                    s.setAdminId(rs.getLong("admin_id"));
                    s.setReason(rs.getString("reason"));
                    s.setStartDate(rs.getTimestamp("start_date").toLocalDateTime());
                    s.setActive(rs.getBoolean("is_active"));

                    Timestamp endTs = rs.getTimestamp("end_date");
                    if (endTs != null)
                        s.setEndDate(endTs.toLocalDateTime());

                    return s;
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error buscando suspensión por ID", e);
        }
        return null;
    }

    @Override
    public void update(Suspension entity) {
        throw new UnsupportedOperationException("Actualizar suspensión no implementado.");
    }

    @Override
    public void delete(Long id) {
        throw new UnsupportedOperationException("Eliminar suspensión no permitido (auditoría).");
    }

    @Override
    public boolean existsById(Long id) {
        return findById(id) != null;
    }

    @Override
    public List<Suspension> findAll() {
        throw new UnsupportedOperationException("Listar todas las suspensiones no implementado.");
    }

    @Override
    public List<Suspension> findAll(int offset, int limit) {
        throw new UnsupportedOperationException("Paginación no implementada.");
    }

    @Override
    public List<Suspension> findAll(int offset, int limit, String sortBy, String sortDirection) {
        throw new UnsupportedOperationException("Paginación no implementada.");
    }

    @Override
    public List<Suspension> findAll(int offset, int limit, String sortBy, String sortDirection, String search) {
        throw new UnsupportedOperationException("Búsqueda no implementada.");
    }

    @Override
    public long countAll() {
        return 0;
    }

    @Override
    public long countAll(String search) {
        return 0;
    }
}