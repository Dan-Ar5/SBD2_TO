package com.library.books.repository.author;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.library.books.model.Author;
import com.library.common.db.DBConnection;
import com.library.common.exception.DataAccessException;

public class AuthorRepository implements IAuthorRepository {

    private static final String INSERT = "INSERT INTO authors (first_name, last_name, biography, created_at, updated_at) VALUES (?, ?, ?, NOW(), NOW())";
    private static final String UPDATE = "UPDATE authors SET first_name=?, last_name=?, biography=?, updated_at=NOW() WHERE author_id=?";
    private static final String DELETE = "DELETE FROM authors WHERE author_id=?";
    private static final String FIND_BY_ID = "SELECT * FROM authors WHERE author_id=?";

    private static final String EXISTS_BY_NAME = "SELECT 1 FROM authors WHERE first_name=? AND last_name=? LIMIT 1";
    private static final String EXISTS_BY_NAME_NOT_ID = "SELECT 1 FROM authors WHERE first_name=? AND last_name=? AND author_id != ? LIMIT 1";

    private static final String CHECK_HAS_BOOKS = "SELECT 1 FROM book_authors WHERE author_id = ? LIMIT 1";

    private static final String FIND_ALL_BASE = "SELECT * FROM authors WHERE 1=1 ";
    private static final String COUNT_ALL_BASE = "SELECT COUNT(*) FROM authors WHERE 1=1 ";

    @Override
    public void save(Author entity) {
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, entity.getFirstName());
            ps.setString(2, entity.getLastName());
            ps.setString(3, entity.getBiography());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next())
                    entity.setAuthorId(rs.getLong(1));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error guardando autor", e);
        }
    }

    @Override
    public void update(Author entity) {
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(UPDATE)) {

            ps.setString(1, entity.getFirstName());
            ps.setString(2, entity.getLastName());
            ps.setString(3, entity.getBiography());
            ps.setLong(4, entity.getAuthorId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Error actualizando autor", e);
        }
    }

    @Override
    public void delete(Long id) {
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(DELETE)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Error eliminando autor (¿Tiene libros asociados?)", e);
        }
    }

    @Override
    public Author findById(Long id) {
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(FIND_BY_ID)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error buscando autor", e);
        }
    }

    @Override
    public List<Author> findAll(int offset, int limit, String sortBy, String sortDir, String search) {
        List<Author> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(FIND_ALL_BASE);

        if (search != null && !search.isBlank()) {
            sql.append("AND (first_name LIKE ? OR last_name LIKE ?) ");
        }

        String validSort = switch (sortBy) {
            case "firstName" -> "first_name";
            case "lastName" -> "last_name";
            default -> "author_id";
        };
        String validDir = "DESC".equalsIgnoreCase(sortDir) ? "DESC" : "ASC";

        sql.append(String.format("ORDER BY %s %s LIMIT ? OFFSET ?", validSort, validDir));

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            int idx = 1;
            if (search != null && !search.isBlank()) {
                ps.setString(idx++, "%" + search + "%");
                ps.setString(idx++, "%" + search + "%");
            }
            ps.setInt(idx++, limit);
            ps.setInt(idx++, offset);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    list.add(map(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error listando autores", e);
        }
        return list;
    }

    @Override
    public long countAll(String search) {
        StringBuilder sql = new StringBuilder(COUNT_ALL_BASE);
        if (search != null && !search.isBlank()) {
            sql.append("AND (first_name LIKE ? OR last_name LIKE ?) ");
        }
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            if (search != null && !search.isBlank()) {
                ps.setString(1, "%" + search + "%");
                ps.setString(2, "%" + search + "%");
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error contando autores", e);
        }
    }

    @Override
    public boolean existsByName(String firstName, String lastName) {
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(EXISTS_BY_NAME)) {
            ps.setString(1, firstName);
            ps.setString(2, lastName);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error verificando existencia", e);
        }
    }

    @Override
    public boolean existsByNameAndIdNot(String firstName, String lastName, Long id) {
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(EXISTS_BY_NAME_NOT_ID)) {
            ps.setString(1, firstName);
            ps.setString(2, lastName);
            ps.setLong(3, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error verificando existencia en update", e);
        }
    }

    private Author map(ResultSet rs) throws SQLException {
        Author a = new Author();
        a.setAuthorId(rs.getLong("author_id"));
        a.setFirstName(rs.getString("first_name"));
        a.setLastName(rs.getString("last_name"));
        a.setBiography(rs.getString("biography"));
        return a;
    }

    @Override
    public List<Author> findAll() {
        return findAll(0, 100, null, null, null);
    }

    @Override
    public boolean existsById(Long id) {
        return findById(id) != null;
    }

    @Override
    public boolean hasBooks(Long authorId) {
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(CHECK_HAS_BOOKS)) {

            ps.setLong(1, authorId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error verificando dependencias del autor", e);
        }
    }
}