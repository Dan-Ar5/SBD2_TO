package com.library.books.repository;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.library.books.model.Book;
import com.library.common.db.DBConnection;

public class BookRepository {

    //Create a book
    public void save(Book b) {
        String query = "INSERT INTO books (title, author, publisher, publication_year, isbn, category_id, cover_image, description, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW())";
        Connection con = DBConnection.getConnection();
        try (PreparedStatement ps = con.prepareStatement(query, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, b.getTitle());
            ps.setString(2, b.getAuthor());
            ps.setString(3, b.getPublisher());
            ps.setInt(4, b.getPublicationYear());
            ps.setString(5, b.getIsbn());
            ps.setLong(6, b.getCategoryId());
            ps.setString(7, b.getCoverImage());
            ps.setString(8,  b.getDescription());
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
        String query = "UPDATE books SET title = ?, author = ?, publisher = ?, publication_year = ?, isbn = ?, category_id = ?, cover_image = ?, description = ?, updated_at = NOW() WHERE book_id = ?";
        Connection con = DBConnection.getConnection();
        try (PreparedStatement ps = con.prepareStatement(query)) {
            ps.setString(1, b.getTitle());
            ps.setString(2, b.getAuthor());
            ps.setString(3, b.getPublisher());
            ps.setInt(4, b.getPublicationYear());
            ps.setString(5, b.getIsbn());
            ps.setLong(6, b.getCategoryId());
            ps.setString(7, b.getCoverImage());
            ps.setString(8,  b.getDescription());
            ps.setLong(9, b.getBookId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error updating book", e);
        }
    }
    //Delete a book
    public void delete(long bookId) {
        String query = "DELETE FROM books WHERE book_id = ?";
        Connection con = DBConnection.getConnection();
        try (PreparedStatement ps = con.prepareStatement(query)) {
            ps.setLong(1, bookId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting book", e);
        }
    }
    //Find a book by ID
    public Book findById(long bookId) {
        String query = "SELECT * FROM books WHERE book_id = ? LIMIT 1";
        Connection con = DBConnection.getConnection();
        try (PreparedStatement ps = con.prepareStatement(query)) {
            ps.setLong(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Book book = new Book();
                    book.setBookId(rs.getLong("book_id"));
                    book.setTitle(rs.getString("title"));
                    book.setAuthor(rs.getString("author"));
                    book.setPublisher(rs.getString("publisher"));
                    book.setPublicationYear(rs.getInt("publication_year"));
                    book.setIsbn(rs.getString("isbn"));
                    book.setCategoryId(rs.getLong("category_id"));
                    book.setCoverImage(rs.getString("cover_image"));
                    book.setDescription(rs.getString("description"));
                    book.setCreatedAt(rs.getString("created_at"));
                    book.setUpdatedAt(rs.getString("updated_at"));
                    return book;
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
        String query = "SELECT * FROM books;";
        Connection con = DBConnection.getConnection();
        try (PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Book book = new Book();
                book.setBookId(rs.getLong("book_id"));
                book.setTitle(rs.getString("title"));
                book.setAuthor(rs.getString("author"));
                book.setPublisher(rs.getString("publisher"));
                book.setPublicationYear(rs.getInt("publication_year"));
                book.setIsbn(rs.getString("isbn"));
                book.setCategoryId(rs.getLong("category_id"));
                book.setCoverImage(rs.getString("cover_image"));
                book.setDescription(rs.getString("description"));
                book.setCreatedAt(rs.getString("created_at"));
                book.setUpdatedAt(rs.getString("updated_at"));
                books.add(book);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching books", e);
        }
        return books;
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
        Connection con = DBConnection.getConnection();
        try (PreparedStatement ps = con.prepareStatement(query)) {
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
                    Book book = new Book();
                    book.setBookId(rs.getLong("book_id"));
                    book.setTitle(rs.getString("title"));
                    book.setAuthor(rs.getString("author"));
                    book.setPublisher(rs.getString("publisher"));
                    book.setPublicationYear(rs.getInt("publication_year"));
                    book.setIsbn(rs.getString("isbn"));
                    book.setCategoryId(rs.getLong("category_id"));
                    book.setCoverImage(rs.getString("cover_image"));
                    book.setDescription(rs.getString("description"));
                    book.setCreatedAt(rs.getString("created_at"));
                    book.setUpdatedAt(rs.getString("updated_at"));
                    books.add(book);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error filtering books", e);
        }
        return books;
    }
    

}