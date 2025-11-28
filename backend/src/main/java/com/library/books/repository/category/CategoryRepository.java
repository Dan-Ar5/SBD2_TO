package com.library.books.repository.category;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.library.books.model.Category;
import com.library.common.db.DBConnection;

public class CategoryRepository implements ICategoryRepository {
    
    // Create a category
    public void save(Category category) {
        String query = "INSERT INTO categories (name, description) VALUES (?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, category.getName());
            ps.setString(2, category.getDescription());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    category.setCategoryId(rs.getLong(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error saving category", e);
        }
    }

    // Update a category
    public void update(Category category) {
        String query = "UPDATE categories SET name = ?, description = ? WHERE category_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setString(1, category.getName());
            ps.setString(2, category.getDescription());
            ps.setLong(3, category.getCategoryId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error updating category", e);
        }
    }

    // Delete a category
    public void delete(Long categoryId) {
        String query = "DELETE FROM categories WHERE category_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setLong(1, categoryId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting category", e);
        }
    }

    // Find a category by ID
    public Category findById(Long categoryId) {
        String query = "SELECT * FROM categories WHERE category_id = ? LIMIT 1";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setLong(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Category category = new Category();
                    category.setCategoryId(rs.getLong("category_id"));
                    category.setName(rs.getString("name"));
                    category.setDescription(rs.getString("description"));
                    return category;
                } else {
                    return null;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching category by ID", e);
        }
    }
    // find all categories
    public List<Category> findAll() {
        List<Category> categories = new ArrayList<>();
        String query = "SELECT * FROM categories";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Category category = new Category();
                category.setCategoryId(rs.getLong("category_id"));
                category.setName(rs.getString("name"));
                category.setDescription(rs.getString("description"));
                categories.add(category);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching all categories", e);
        }
        return categories;
    }
    // Find all categories with pagination
    public List<Category> findAll(int offset, int limit, String sortBy, String sortDir) {
        List<Category> categories = new ArrayList<>();
        
        // Validar columnas permitidas para ordenamiento
        String validColumn = "category_id"; // Default
        switch (sortBy.toLowerCase()) {
            case "name":
            case "description":
                validColumn = sortBy;
                break;
        }
        
        // Validar dirección de ordenamiento
        String validDirection = sortDir.equalsIgnoreCase("desc") ? "DESC" : "ASC";
        
        String query = String.format("SELECT * FROM categories ORDER BY %s %s LIMIT ? OFFSET ?", validColumn, validDirection);
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setInt(1, limit);
            ps.setInt(2, offset);
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Category category = new Category();
                    category.setCategoryId(rs.getLong("category_id"));
                    category.setName(rs.getString("name"));
                    category.setDescription(rs.getString("description"));
                    categories.add(category);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching categories with pagination", e);
        }
        return categories;
    }
    
    public boolean existsById(Long categoryId) {
        String query = "SELECT 1 FROM categories WHERE category_id = ? LIMIT 1";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setLong(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error checking existence of category", e);
        }
    }
    //Count total categories
    public long countAll() {
        String query = "SELECT COUNT(*) FROM categories";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error counting categories", e);
        }
        return 0;
    }

    // Filter categories by name and/or description
    public List<Category> filter(String name, String description) {
        List<Category> categories = new ArrayList<>();
        StringBuilder queryBuilder = new StringBuilder("SELECT * FROM categories WHERE 1=1");
        
        if (name != null && !name.trim().isEmpty()) {
            queryBuilder.append(" AND name LIKE ?");
        }
        
        if (description != null && !description.trim().isEmpty()) {
            queryBuilder.append(" AND description LIKE ?");
        }
        
        String query = queryBuilder.toString();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            int paramIndex = 1;
            
            if (name != null && !name.trim().isEmpty()) {
                ps.setString(paramIndex++, "%" + name + "%");
            }
            
            if (description != null && !description.trim().isEmpty()) {
                ps.setString(paramIndex++, "%" + description + "%");
            }
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Category category = new Category();
                    category.setCategoryId(rs.getLong("category_id"));
                    category.setName(rs.getString("name"));
                    category.setDescription(rs.getString("description"));
                    categories.add(category);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error filtering categories", e);
        }
        return categories;
    }

    @Override
    public List<Category> findAll(int offset, int limit) {
        throw new UnsupportedOperationException("Unimplemented method 'findAll'");
    }

    @Override
    public List<Category> findAll(int offset, int limit, String sortBy, String sortDirection, String search) {
        throw new UnsupportedOperationException("Unimplemented method 'findAll'");
    }

    @Override
    public long countAll(String search) {
        throw new UnsupportedOperationException("Unimplemented method 'countAll'");
    }

    
}
