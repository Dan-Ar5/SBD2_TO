package com.library.books.repository.category;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import com.library.books.model.Category;
import com.library.common.db.DBConnection;
import com.library.common.exception.BadRequestException;
import com.library.common.exception.DataAccessException;

public class CategoryRepository implements ICategoryRepository {

    private static final String INSERT = "INSERT INTO categories (name, description) VALUES (?, ?)";
    private static final String UPDATE = "UPDATE categories SET name = ?, description = ? WHERE category_id = ?";
    private static final String DELETE = "DELETE FROM categories WHERE category_id = ?";
    private static final String FIND_BY_ID = "SELECT * FROM categories WHERE category_id = ?";

    private static final String EXISTS_BY_ID = "SELECT 1 FROM categories WHERE category_id = ? LIMIT 1";
    private static final String EXISTS_BY_NAME = "SELECT 1 FROM categories WHERE name = ? LIMIT 1";
    private static final String EXISTS_BY_NAME_AND_ID_NOT = "SELECT 1 FROM categories WHERE name = ? AND category_id != ? LIMIT 1";
    private static final String COUNT_BOOKS_BY_CATEGORY = "SELECT COUNT(*) FROM books WHERE category_id = ?";

    private static final String FIND_ALL_BASE = "SELECT * FROM categories WHERE 1=1 ";
    private static final String COUNT_ALL_BASE = "SELECT COUNT(*) FROM categories WHERE 1=1 ";

    @Override
    public void save(Category category) {
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, category.getName());
            ps.setString(2, category.getDescription());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    category.setCategoryId(rs.getLong(1));
                }
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new BadRequestException("Ya existe una categoría con ese nombre.");
        } catch (SQLException e) {
            throw new DataAccessException("Error guardando categoría", e);
        }
    }

    @Override
    public void update(Category category) {
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(UPDATE)) {

            ps.setString(1, category.getName());
            ps.setString(2, category.getDescription());
            ps.setLong(3, category.getCategoryId());

            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new BadRequestException("El nombre de la categoría ya está en uso.");
        } catch (SQLException e) {
            throw new DataAccessException("Error actualizando categoría", e);
        }
    }

    @Override
    public void delete(Long id) {
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(DELETE)) {

            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Error eliminando categoría", e);
        }
    }

    @Override
    public Category findById(Long id) {
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(FIND_BY_ID)) {

            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error buscando categoría por ID", e);
        }
    }

    @Override
    public List<Category> findAll(int offset, int limit, String sortBy, String sortDir, String search) {
        List<Category> categories = new ArrayList<>();

        StringBuilder sql = new StringBuilder(FIND_ALL_BASE);

        if (search != null && !search.isBlank()) {
            sql.append("AND (name LIKE ? OR description LIKE ?) ");
        }

        String validSort = validateSort(sortBy);
        String validDir = "DESC".equalsIgnoreCase(sortDir) ? "DESC" : "ASC";
        sql.append(String.format("ORDER BY %s %s LIMIT ? OFFSET ?", validSort, validDir));

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            int idx = 1;
            if (search != null && !search.isBlank()) {
                String term = "%" + search + "%";
                ps.setString(idx++, term);
                ps.setString(idx++, term);
            }
            ps.setInt(idx++, limit);
            ps.setInt(idx++, offset);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    categories.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error listando categorías", e);
        }
        return categories;
    }

    @Override
    public long countAll(String search) {
        StringBuilder sql = new StringBuilder(COUNT_ALL_BASE);
        if (search != null && !search.isBlank()) {
            sql.append("AND (name LIKE ? OR description LIKE ?) ");
        }

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            if (search != null && !search.isBlank()) {
                String term = "%" + search + "%";
                ps.setString(1, term);
                ps.setString(2, term);
            }

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error contando categorías", e);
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
            throw new DataAccessException("Error verificando existencia de categoría", e);
        }
    }

    @Override
    public boolean existsByName(String name) {
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(EXISTS_BY_NAME)) {

            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error verificando existencia de categoría", e);
        }
    }

    @Override
    public boolean existsByNameAndIdNot(String name, Long id) {
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(EXISTS_BY_NAME_AND_ID_NOT)) {

            ps.setString(1, name);
            ps.setLong(2, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error verificando duplicados en actualización", e);
        }
    }

    @Override
    public long countBooksByCategory(Long categoryId) {
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(COUNT_BOOKS_BY_CATEGORY)) {

            ps.setLong(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error contando libros de la categoría", e);
        }
    }

    private Category mapRow(ResultSet rs) throws SQLException {
        Category c = new Category();
        c.setCategoryId(rs.getLong("category_id"));
        c.setName(rs.getString("name"));
        c.setDescription(rs.getString("description"));
        return c;
    }

    private String validateSort(String sortBy) {
        if (sortBy == null)
            return "category_id";
        return switch (sortBy.toLowerCase()) {
            case "name", "description" -> sortBy;
            default -> "category_id";
        };
    }

    @Override
    public List<Category> findAll() {
        return findAll(0, 1000, null, null, null);
    }


}