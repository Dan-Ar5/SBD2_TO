package com.library.books.repository.ratings;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.library.books.model.Rating;
import com.library.common.db.DBConnection;

public class RatingRepository implements IRatingRepository {
    
    @Override
    public void save(Rating entity) {
        String query = "INSERT INTO ratings (user_id, book_id, rating, review, created_at, updated_at) VALUES (?, ?, ?, ?, NOW(), NOW())";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query, PreparedStatement.RETURN_GENERATED_KEYS)) {
            setRatingParameters(ps, entity, false);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    entity.setRatingId(rs.getLong(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error saving rating", e);
        }
    }

    @Override
    public void update(Rating entity) {
        String query = "UPDATE ratings SET user_id = ?, book_id = ?, rating = ?, review = ?, updated_at = NOW() WHERE rating_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            setRatingParameters(ps, entity, true);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error updating rating", e);
        }
    }

    @Override
    public void delete(Long id) {
        String query = "DELETE FROM ratings WHERE rating_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting rating", e);
        }
    }

    @Override
    public Rating findById(Long id) {
        String query = "SELECT * FROM ratings WHERE rating_id = ? LIMIT 1";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToRating(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding rating by ID", e);
        }
    }

    @Override
    public List<Rating> findAll() {
        List<Rating> ratings = new ArrayList<>();
        String query = "SELECT * FROM ratings ORDER BY created_at DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ratings.add(mapResultSetToRating(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching all ratings", e);
        }
        return ratings;
    }

    @Override
    public List<Rating> findAll(int page, int size, String sortBy, String sortOrder) {
        List<Rating> ratings = new ArrayList<>();
        
        // Validar columnas permitidas para ordenamiento
        String validColumn = validateSortColumn(sortBy);
        
        // Validar dirección de ordenamiento
        String validDirection = sortOrder.equalsIgnoreCase("desc") ? "DESC" : "ASC";
        
        String query = String.format("SELECT * FROM ratings ORDER BY %s %s LIMIT ? OFFSET ?", validColumn, validDirection);
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setInt(1, size);
            ps.setInt(2, page * size); // page es base 0
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ratings.add(mapResultSetToRating(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching ratings with pagination", e);
        }
        return ratings;
    }

    @Override
    public boolean existsById(Long id) {
        String query = "SELECT 1 FROM ratings WHERE rating_id = ? LIMIT 1";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error checking existence of rating by ID", e);
        }
    }
    
    /**
     * Busca todas las calificaciones de un libro específico
     */
    public List<Rating> findByBookId(Long bookId) {
        List<Rating> ratings = new ArrayList<>();
        String query = "SELECT * FROM ratings WHERE book_id = ? ORDER BY created_at DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setLong(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ratings.add(mapResultSetToRating(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching ratings by book ID", e);
        }
        return ratings;
    }
    
    /**
     * Busca todas las calificaciones de un usuario específico
     */
    public List<Rating> findByUserId(Long userId) {
        List<Rating> ratings = new ArrayList<>();
        String query = "SELECT * FROM ratings WHERE user_id = ? ORDER BY created_at DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ratings.add(mapResultSetToRating(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching ratings by user ID", e);
        }
        return ratings;
    }
    
    /**
     * Busca una calificación específica de un usuario para un libro
     */
    public Rating findByUserIdAndBookId(Long userId, Long bookId) {
        String query = "SELECT * FROM ratings WHERE user_id = ? AND book_id = ? LIMIT 1";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setLong(1, userId);
            ps.setLong(2, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToRating(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching rating by user and book ID", e);
        }
    }
    
    /**
     * Calcula el promedio de calificaciones para un libro
     */
    public double getAverageRatingByBookId(Long bookId) {
        String query = "SELECT AVG(rating) as average_rating FROM ratings WHERE book_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setLong(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("average_rating");
                }
                return 0.0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error calculating average rating for book", e);
        }
    }
    
    /**
     * Cuenta el total de calificaciones para un libro
     */
    public long countRatingsByBookId(Long bookId) {
        return executeCountQuery("SELECT COUNT(*) FROM ratings WHERE book_id = ?", bookId);
    }
    
    /**
     * Cuenta el total de calificaciones de un usuario
     */
    public long countRatingsByUserId(Long userId) {
        return executeCountQuery("SELECT COUNT(*) FROM ratings WHERE user_id = ?", userId);
    }
    
    /**
     * Cuenta el total de calificaciones
     */
    public long countAll() {
        String query = "SELECT COUNT(*) FROM ratings";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error counting all ratings", e);
        }
        return 0;
    }
    
    // ================ MÉTODOS PRIVADOS COMUNES ================
    
    /**
     * Mapea un ResultSet a un objeto Rating
     */
    private Rating mapResultSetToRating(ResultSet rs) throws SQLException {
        Rating rating = new Rating();
        rating.setRatingId(rs.getLong("rating_id"));
        rating.setUserId(rs.getLong("user_id"));
        rating.setBookId(rs.getLong("book_id"));
        rating.setRating(rs.getInt("rating"));
        rating.setReview(rs.getString("review"));
        return rating;
    }
    
    /**
     * Configura los parámetros de un PreparedStatement con los datos del rating
     */
    private void setRatingParameters(PreparedStatement ps, Rating rating, boolean isUpdate) throws SQLException {
        ps.setLong(1, rating.getUserId());
        ps.setLong(2, rating.getBookId());
        ps.setInt(3, rating.getRating());
        ps.setString(4, rating.getReview());
        
        if (isUpdate) {
            ps.setLong(5, rating.getRatingId());
        }
    }
    
    /**
     * Valida y retorna una columna permitida para ordenamiento
     */
    private String validateSortColumn(String sortBy) {
        if (sortBy == null || sortBy.isEmpty()) {
            return "created_at";
        }
        
        switch (sortBy.toLowerCase()) {
            case "rating_id":
            case "user_id":
            case "book_id":
            case "rating":
            case "created_at":
            case "updated_at":
                return sortBy;
            default:
                return "created_at"; // Default
        }
    }
    
    /**
     * Ejecuta una query de conteo con un parámetro
     */
    private long executeCountQuery(String query, Long parameter) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setLong(1, parameter);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error executing count query", e);
        }
        return 0;
    }

    @Override
    public long countAll(String search) {
        throw new UnsupportedOperationException("Unimplemented method 'countAll'");
    }

    @Override
    public List<Rating> findAll(int offset, int limit) {
        throw new UnsupportedOperationException("Unimplemented method 'findAll'");
    }

    @Override
    public List<Rating> findAll(int offset, int limit, String sortBy, String sortDirection, String search) {
        throw new UnsupportedOperationException("Unimplemented method 'findAll'");
    }

    
}
