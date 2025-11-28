package com.library.books.repository.book;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.library.books.model.Author;
import com.library.books.model.Book;
import com.library.common.db.DBConnection;

public class BookRepository implements IBookRepository {
    //Obtener autores
    public List<Author> getAuthorsByBookId(Long bookId) {
        List<Author> authors = new ArrayList<>();
        String query = "SELECT a.author_id, a.first_name, a.last_name, a.biography, ba.is_primary " +
                       "FROM authors a " +
                       "JOIN book_authors ba ON a.author_id = ba.author_id " +
                       "WHERE ba.book_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setLong(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Author author = new Author();
                    author.setAuthorId(rs.getLong("author_id"));
                    author.setFirstName(rs.getString("first_name"));
                    author.setLastName(rs.getString("last_name"));
                    author.setBiography(rs.getString("biography"));
                    author.setIsPrimary(rs.getBoolean("is_primary"));
                    authors.add(author);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching authors by book ID", e);
        }
        return authors;
    }
    //Create a book
    public void save(Book b) {
        String query = "INSERT INTO books (title, publisher, publication_year, isbn, category_id, cover_image, description, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, NOW(), NOW())";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query, PreparedStatement.RETURN_GENERATED_KEYS)) {
            setBookParameters(ps, b, false);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    b.setBookId(rs.getLong(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error saving book", e);
        }
    }
    //Update a book
    public void update(Book b) {
        String query = "UPDATE books SET title = ?, publisher = ?, publication_year = ?, isbn = ?, category_id = ?, cover_image = ?, description = ?, updated_at = NOW() WHERE book_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            setBookParameters(ps, b, true);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error updating book", e);
        }
    }
    //Delete a book
    public void delete(Long bookId) {
        String query = "DELETE FROM books WHERE book_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setLong(1, bookId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting book", e);
        }
    }
    //Find a book by ID
    public Book findById(Long bookId) {
        String query = "SELECT * FROM books WHERE book_id = ? LIMIT 1";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setLong(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToBook(rs);
                } else {
                    return null;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching book by ID", e);
        }
    }
    //Find all books
    public List<Book> findAll() {
        List<Book> books = new ArrayList<>();
        String query = "SELECT * FROM books";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                books.add(mapResultSetToBook(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching all books", e);
        }
        return books;
    }
    //Find all books with pagination
    public List<Book> findAll(int offset, int limit) {
        return findAll(offset, limit, "", "");
    }
    //Find all books with pagination
    public List<Book> findAll(int offset, int limit, String sortBy , String sortDir) {
        List<Book> books = new ArrayList<>();
        
        // Validar columnas permitidas para ordenamiento
        String validColumn = "book_id"; // Default
        switch (sortBy.toLowerCase()) {
            case "title":
            case "author":
            case "publisher":
            case "publication_year":
            case "isbn":
            case "category_id":
            case "created_at":
            case "updated_at":
                validColumn = sortBy;
                break;
        }
        
        // Validar dirección de ordenamiento
        String validDirection = sortDir.equalsIgnoreCase("desc") ? "DESC" : "ASC";
        
        String query = String.format("SELECT * FROM books ORDER BY %s %s LIMIT ? OFFSET ?", validColumn, validDirection);
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setInt(1, limit);
            ps.setInt(2, offset);
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    books.add(mapResultSetToBook(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching books with pagination", e);
        }
        return books;
    }
    
    public boolean existsById(Long bookId) {
        String query = "SELECT 1 FROM books WHERE book_id = ? LIMIT 1";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setLong(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error checking existence of book by ID", e);
        }
    }
    //Count total books
    public long countAll() {
        String query = "SELECT COUNT(*) FROM books";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error counting books", e);
        }
        return 0;
    }
    //filter books by title, author or category
    public List<Book> filter(String title, String author, Long categoryId) {
        List<Book> books = new ArrayList<>();
        StringBuilder queryBuilder = new StringBuilder("SELECT * FROM books WHERE 1=1");
        if (title != null && !title.isEmpty()) {
            queryBuilder.append(" AND title LIKE ?");
        }
        if (author != null && !author.isEmpty()) {
            queryBuilder.append(" AND author LIKE ?");
        }
        if (categoryId != null) {
            queryBuilder.append(" AND category_id = ?");
        }
        String query = queryBuilder.toString();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            int paramIndex = 1;
            if (title != null && !title.isEmpty()) {
                ps.setString(paramIndex++, "%" + title + "%");
            }
            if (author != null && !author.isEmpty()) {
                ps.setString(paramIndex++, "%" + author + "%");
            }
            if (categoryId != null) {
                ps.setLong(paramIndex++, categoryId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    books.add(mapResultSetToBook(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error filtering books", e);
        }
        return books;
    }

    /**
     * Mapea un ResultSet a un objeto Book
     */
    private Book mapResultSetToBook(ResultSet rs) throws SQLException {
        Book book = new Book();
        book.setBookId(rs.getLong("book_id"));
        book.setTitle(rs.getString("title"));
        book.setPublisher(rs.getString("publisher"));
        book.setPublicationYear(rs.getInt("publication_year"));
        book.setIsbn(rs.getString("isbn"));
        book.setCategoryId(rs.getLong("category_id"));
        book.setCoverImage(rs.getString("cover_image"));
        book.setDescription(rs.getString("description"));
        book.setCreatedAt(rs.getString("created_at"));
        book.setUpdatedAt(rs.getString("updated_at"));
        return book;
    }

    /**
     * Configura los parámetros de un PreparedStatement con los datos del libro
     */
    private void setBookParameters(PreparedStatement ps, Book book, boolean isUpdate) throws SQLException {
        ps.setString(1, book.getTitle());
        ps.setString(2, book.getPublisher());
        ps.setInt(3, book.getPublicationYear());
        ps.setString(4, book.getIsbn());
        ps.setLong(5, book.getCategoryId());
        ps.setString(6, book.getCoverImage());
        ps.setString(7, book.getDescription());
        
        if (isUpdate) {
            ps.setLong(8, book.getBookId());
        }
    }
    @Override
    public List<Book> findAll(int offset, int limit, String sortBy, String sortDirection, String search) {
        throw new UnsupportedOperationException("Unimplemented method 'findAll'");
    }
    @Override
    public long countAll(String search) {
        throw new UnsupportedOperationException("Unimplemented method 'countAll'");
    }
    

}