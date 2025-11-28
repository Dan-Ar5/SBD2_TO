package com.library.books.repository.author;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.library.books.model.Author;
import com.library.common.db.DBConnection;
import com.library.common.repository.CrudRepository;

public class AuthorRepository implements CrudRepository<Author, Long> {
    
    @Override
    public void save(Author entity) {
        String query = "INSERT INTO authors (first_name, last_name, biography, is_primary, created_at, updated_at) VALUES (?, ?, ?, ?, NOW(), NOW())";
        
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query, PreparedStatement.RETURN_GENERATED_KEYS)) {
            setAuthorParameters(ps, entity, false);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    entity.setAuthorId(rs.getLong(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error saving author", e);
        }
    }
    
    @Override
    public void update(Author entity) {
        String query = "UPDATE authors SET first_name = ?, last_name = ?, biography = ?, is_primary = ?, updated_at = NOW() WHERE author_id = ?";
        
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            setAuthorParameters(ps, entity, true);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error updating author", e);
        }
    }
    
    @Override
    public void delete(Long id) {
        String query = "DELETE FROM authors WHERE author_id = ?";
        
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting author", e);
        }
    }
    
    @Override
    public Author findById(Long id) {
        String query = "SELECT * FROM authors WHERE author_id = ? LIMIT 1";
        
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToAuthor(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding author by ID", e);
        }
    }
    
    @Override
    public List<Author> findAll() {
        List<Author> authors = new ArrayList<>();
        String query = "SELECT * FROM authors ORDER BY first_name, last_name";
        
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                authors.add(mapResultSetToAuthor(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching all authors", e);
        }
        return authors;
    }
    
    @Override
    public List<Author> findAll(int page, int size, String sortBy, String sortOrder) {
        List<Author> authors = new ArrayList<>();
        
        // Validar columnas permitidas para ordenamiento
        String validColumn = validateSortColumn(sortBy);
        
        // Validar dirección de ordenamiento
        String validDirection = sortOrder.equalsIgnoreCase("desc") ? "DESC" : "ASC";
        
        String query = String.format("SELECT * FROM authors ORDER BY %s %s LIMIT ? OFFSET ?", validColumn, validDirection);
        
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setInt(1, size);
            ps.setInt(2, page * size); // page es base 0
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    authors.add(mapResultSetToAuthor(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching authors with pagination", e);
        }
        return authors;
    }
    
    @Override
    public boolean existsById(Long id) {
        String query = "SELECT 1 FROM authors WHERE author_id = ? LIMIT 1";
        
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error checking existence of author by ID", e);
        }
    }
    
    /**
     * Cuenta el total de autores
     */
    public long countAll() {
        String query = "SELECT COUNT(*) FROM authors";
        
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error counting all authors", e);
        }
        return 0;
    }
    
    // ================ MÉTODOS PRIVADOS COMUNES ================
    
    /**
     * Mapea un ResultSet a un objeto Author
     */
    private Author mapResultSetToAuthor(ResultSet rs) throws SQLException {
        Author author = new Author();
        author.setAuthorId(rs.getLong("author_id"));
        author.setFirstName(rs.getString("first_name"));
        author.setLastName(rs.getString("last_name"));
        author.setBiography(rs.getString("biography"));
        author.setIsPrimary(rs.getBoolean("is_primary"));
        return author;
    }
    
    /**
     * Configura los parámetros de un PreparedStatement con los datos del autor
     */
    private void setAuthorParameters(PreparedStatement ps, Author author, boolean isUpdate) throws SQLException {
        ps.setString(1, author.getFirstName());
        ps.setString(2, author.getLastName());
        ps.setString(3, author.getBiography());
        ps.setBoolean(4, author.isPrimary());
        
        if (isUpdate) {
            ps.setLong(5, author.getAuthorId());
        }
    }
    
    /**
     * Valida y retorna una columna permitida para ordenamiento
     */
    private String validateSortColumn(String sortBy) {
        if (sortBy == null || sortBy.isEmpty()) {
            return "first_name";
        }
        
        switch (sortBy.toLowerCase()) {
            case "author_id":
            case "first_name":
            case "last_name":
            case "is_primary":
            case "created_at":
            case "updated_at":
                return sortBy;
            default:
                return "first_name"; // Default
        }
    }

    @Override
    public List<Author> findAll(int offset, int limit) {
        throw new UnsupportedOperationException("Unimplemented method 'findAll'");
    }

    @Override
    public List<Author> findAll(int offset, int limit, String sortBy, String sortDirection, String search) {
        throw new UnsupportedOperationException("Unimplemented method 'findAll'");
    }

    @Override
    public long countAll(String search) {
        throw new UnsupportedOperationException("Unimplemented method 'countAll'");
    }

    
}