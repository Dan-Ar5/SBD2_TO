package com.library.users.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.library.common.db.DBConnection;
import com.library.common.exception.DataAccessException;
import com.library.users.model.User;

public class UserRepository implements IUserRepository {
    private static final String INSERT = """
                INSERT INTO users (
                    first_name, last_name, dni, email, password, role_id,
                    profile_image, enabled, suspended, accepted_terms, email_recommendations
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
    private static final String UPDATE = """
                UPDATE users SET
                    first_name = ?, last_name = ?, dni = ?, email = ?, password = ?,
                    role_id = ?, profile_image = ?, enabled = ?, suspended = ?, strikes = ?,
                    accepted_terms = ?, email_recommendations = ?
                WHERE user_id = ?
            """;
    private static final String FIND_BY_ID = "SELECT * FROM users WHERE user_id = ? LIMIT 1";
    private static final String FIND_BY_DNI = "SELECT * FROM users WHERE dni = ? LIMIT 1";
    private static final String FIND_BY_EMAIL = "SELECT * FROM users WHERE email = ? LIMIT 1";

    private static final String EXISTS_BY_ID = "SELECT 1 FROM users WHERE user_id = ? LIMIT 1";
    private static final String EXISTS_BY_DNI = "SELECT 1 FROM users WHERE dni = ? LIMIT 1";
    private static final String EXISTS_BY_EMAIL = "SELECT 1 FROM users WHERE email = ? LIMIT 1";

    private static final String COUNT_ALL_BASE = "SELECT COUNT(*) FROM users WHERE 1=1 ";

    @Override
    public void save(User entity) {
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, entity.getFirstName());
            ps.setString(2, entity.getLastName());
            ps.setString(3, entity.getDni());
            ps.setString(4, entity.getEmail());
            ps.setString(5, entity.getPassword());
            ps.setLong(6, entity.getRoleId());
            ps.setString(7, entity.getProfileImage());
            ps.setBoolean(8, entity.isEnabled());
            ps.setBoolean(9, entity.isSuspended());
            ps.setBoolean(10, entity.isAcceptedTerms());
            ps.setBoolean(11, entity.isEmailRecommendations());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next())
                    entity.setUserId(rs.getLong(1));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error crítico guardando usuario", e);
        }
    }

    @Override
    public void update(User entity) {
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(UPDATE)) {

            ps.setString(1, entity.getFirstName());
            ps.setString(2, entity.getLastName());
            ps.setString(3, entity.getDni());
            ps.setString(4, entity.getEmail());
            ps.setString(5, entity.getPassword());
            ps.setLong(6, entity.getRoleId());
            ps.setString(7, entity.getProfileImage());
            ps.setBoolean(8, entity.isEnabled());
            ps.setBoolean(9, entity.isSuspended());
            ps.setInt(10, entity.getStrikes());
            ps.setBoolean(11, entity.isAcceptedTerms());
            ps.setBoolean(12, entity.isEmailRecommendations());
            ps.setLong(13, entity.getUserId());

            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Error crítico actualizando usuario ID: " + entity.getUserId(), e);
        }
    }

    @Override
    public User findById(Long id) {
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(FIND_BY_ID)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error buscando usuario por ID", e);
        }
    }

    @Override
    public boolean existsById(Long id) {
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(EXISTS_BY_ID)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error verificando existencia por ID", e);
        }
    }

    @Override
    public List<User> findAll() {
        return findAll(0, 100, "user_id", "ASC", null);
    }

    @Override
    public List<User> findAll(int offset, int limit, String sortBy, String sortDirection, String search) {
        List<User> users = new ArrayList<>();
        String validColumn = validateSortColumn(sortBy);
        String validDirection = "DESC".equalsIgnoreCase(sortDirection) ? "DESC" : "ASC";

        StringBuilder sql = new StringBuilder("SELECT * FROM users WHERE 1=1 ");

        if (search != null && !search.isBlank()) {
            sql.append("AND (first_name LIKE ? OR last_name LIKE ? OR email LIKE ? OR dni LIKE ?) ");
        }

        sql.append(String.format("ORDER BY %s %s LIMIT ? OFFSET ?", validColumn, validDirection));

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            int index = 1;
            if (search != null && !search.isBlank()) {
                String term = "%" + search + "%";
                ps.setString(index++, term);
                ps.setString(index++, term);
                ps.setString(index++, term);
                ps.setString(index++, term);
            }
            ps.setInt(index++, limit);
            ps.setInt(index++, offset);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    users.add(map(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error buscando lista de usuarios", e);
        }
        return users;
    }

    @Override
    public long countAll(String search) {
        StringBuilder sql = new StringBuilder(COUNT_ALL_BASE);
        if (search != null && !search.isBlank()) {
            sql.append("AND (first_name LIKE ? OR last_name LIKE ? OR email LIKE ? OR dni LIKE ?) ");
        }

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (search != null && !search.isBlank()) {
                String term = "%" + search + "%";
                for (int i = 1; i <= 4; i++)
                    ps.setString(i, term);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error contando usuarios", e);
        }
    }

    @Override
    public boolean existsByDni(String dni) {
        return checkExists(EXISTS_BY_DNI, dni);
    }

    @Override
    public boolean existsByEmail(String email) {
        return checkExists(EXISTS_BY_EMAIL, email);
    }

    @Override
    public User findByDni(String dni) {
        return findOne(FIND_BY_DNI, dni);
    }

    @Override
    public User findByEmail(String email) {
        return findOne(FIND_BY_EMAIL, email);
    }

    private boolean checkExists(String sql, String param) {
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error verificando existencia", e);
        }
    }

    private User findOne(String sql, String param) {
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error buscando usuario", e);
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
        u.setStrikes(rs.getInt("strikes"));
        u.setAcceptedTerms(rs.getBoolean("accepted_terms"));
        u.setEmailRecommendations(rs.getBoolean("email_recommendations"));
        u.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        if (rs.getTimestamp("updated_at") != null)
            u.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        return u;
    }

    private String validateSortColumn(String sortBy) {
        if (sortBy == null)
            return "user_id";

        return switch (sortBy.toLowerCase()) {
            case "first_name", "last_name", "dni", "enabled", "suspended", "strikes" -> sortBy;
            default -> "user_id";
        };
    }
}