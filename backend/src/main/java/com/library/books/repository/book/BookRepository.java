package com.library.books.repository.book;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.library.books.dto.book.BookAuthorRequest;
import com.library.books.model.Book;
import com.library.common.db.DBConnection;
import com.library.common.exception.BadRequestException;
import com.library.common.exception.DataAccessException;

public class BookRepository implements IBookRepository {

    private static final String FIND_ALL_QUERY = """
                SELECT b.*,
                    GROUP_CONCAT(
                        CONCAT(a.first_name, ' ', a.last_name, IF(ba.is_primary, ' (Principal)', ''))
                        SEPARATOR ', '
                    ) as authors_display
                FROM books b
                LEFT JOIN book_authors ba ON b.book_id = ba.book_id
                LEFT JOIN authors a ON ba.author_id = a.author_id
                WHERE 1=1
            """;

    private static final String COUNT_ALL_QUERY = """
                SELECT COUNT(DISTINCT b.book_id)
                FROM books b
                LEFT JOIN book_authors ba ON b.book_id = ba.book_id
                LEFT JOIN authors a ON ba.author_id = a.author_id
                WHERE 1=1
            """;

    private static final String INSERT_BOOK = """
                INSERT INTO books (title, publisher, publication_year, isbn, category_id, cover_image, description, stock, available_stock, created_at, updated_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW())
            """;

    private static final String UPDATE_BOOK = """
                UPDATE books SET title=?, publisher=?, publication_year=?, isbn=?, category_id=?, cover_image=?, description=?, stock=?, available_stock=?, updated_at=NOW()
                WHERE book_id=?
            """;

    private static final String INSERT_RELATION = "INSERT INTO book_authors (book_id, author_id, is_primary) VALUES (?, ?, ?)";
    private static final String DELETE_RELATIONS = "DELETE FROM book_authors WHERE book_id = ?";

    private static final String EXISTS_BY_ISBN = "SELECT 1 FROM books WHERE isbn = ? LIMIT 1";
    private static final String EXISTS_BY_ISBN_AND_ID_NOT = "SELECT 1 FROM books WHERE isbn = ? AND book_id != ? LIMIT 1";

    @Override
    public void save(Book book, List<BookAuthorRequest> authors) {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false); // INICIO TX

            long bookId = 0;
            try (PreparedStatement ps = conn.prepareStatement(INSERT_BOOK, Statement.RETURN_GENERATED_KEYS)) {
                setParams(ps, book);
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next())
                        bookId = rs.getLong(1);
                }
            }
            book.setBookId(bookId);

            // Guardar relaciones
            saveRelations(conn, bookId, authors);

            conn.commit(); // FIN TX

        } catch (SQLIntegrityConstraintViolationException e) {
            rollback(conn);
            if (e.getMessage().contains("isbn"))
                throw new BadRequestException("El ISBN ya existe.");
            throw new DataAccessException("Error de integridad", e);
        } catch (SQLException e) {
            rollback(conn);
            throw new DataAccessException("Error guardando libro", e);
        } finally {
            close(conn);
        }
    }

    @Override
    public void update(Book book, List<BookAuthorRequest> authors) {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(UPDATE_BOOK)) {
                setParams(ps, book);
                ps.setLong(10, book.getBookId());
                int rows = ps.executeUpdate();
                if (rows == 0)
                    throw new BadRequestException("El libro no existe.");
            }

            if (authors != null) {
                try (PreparedStatement ps = conn.prepareStatement(DELETE_RELATIONS)) {
                    ps.setLong(1, book.getBookId());
                    ps.executeUpdate();
                }
                saveRelations(conn, book.getBookId(), authors);
            }

            conn.commit();

        } catch (SQLException e) {
            rollback(conn);
            throw new DataAccessException("Error actualizando libro", e);
        } finally {
            close(conn);
        }
    }

    @Override
    public void delete(Long id) {
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement("DELETE FROM books WHERE book_id = ?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Error eliminando libro (¿Tiene préstamos activos?)", e);
        }
    }

    @Override
    public Book findById(Long id) {
        String sql = FIND_ALL_QUERY + " AND b.book_id = ? GROUP BY b.book_id";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error buscando libro", e);
        }
    }

    @Override
    public List<Book> findAll(int offset, int limit, String sortBy, String sortDir, String search) {
        List<Book> books = new ArrayList<>();
        StringBuilder sql = new StringBuilder(FIND_ALL_QUERY);

        if (search != null && !search.isBlank()) {
            sql.append(" AND (b.title LIKE ? OR b.isbn LIKE ? OR CONCAT(a.first_name, ' ', a.last_name) LIKE ?) ");
        }

        sql.append(" GROUP BY b.book_id ");

        String sort = switch (sortBy != null ? sortBy : "") {
            case "title" -> "b.title";
            case "year" -> "b.publication_year";
            case "stock" -> "b.available_stock";
            default -> "b.book_id";
        };
        String dir = "DESC".equalsIgnoreCase(sortDir) ? "DESC" : "ASC";

        sql.append(String.format(" ORDER BY %s %s LIMIT ? OFFSET ?", sort, dir));

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            int idx = 1;
            if (search != null && !search.isBlank()) {
                String term = "%" + search + "%";
                ps.setString(idx++, term);
                ps.setString(idx++, term);
                ps.setString(idx++, term);
            }
            ps.setInt(idx++, limit);
            ps.setInt(idx++, offset);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    books.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error listando libros", e);
        }
        return books;
    }

    @Override
    public long countAll(String search) {
        StringBuilder sql = new StringBuilder(COUNT_ALL_QUERY);
        if (search != null && !search.isBlank()) {
            sql.append(" AND (b.title LIKE ? OR b.isbn LIKE ? OR CONCAT(a.first_name, ' ', a.last_name) LIKE ?) ");
        }

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (search != null && !search.isBlank()) {
                String term = "%" + search + "%";
                ps.setString(1, term);
                ps.setString(2, term);
                ps.setString(3, term);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error contando libros", e);
        }
    }

    @Override
    public boolean existsByIsbn(String isbn) {
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(EXISTS_BY_ISBN)) {
            ps.setString(1, isbn);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error verificando ISBN", e);
        }
    }

    @Override
    public boolean existsByIsbnAndIdNot(String isbn, Long bookId) {
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(EXISTS_BY_ISBN_AND_ID_NOT)) {

            ps.setString(1, isbn);
            ps.setLong(2, bookId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error verificando duplicidad de ISBN en actualización", e);
        }
    }

    // --- HELPERS ---

    private void saveRelations(Connection conn, long bookId, List<BookAuthorRequest> authors) throws SQLException {
        if (authors == null || authors.isEmpty())
            return;
        try (PreparedStatement ps = conn.prepareStatement(INSERT_RELATION)) {
            for (BookAuthorRequest auth : authors) {
                ps.setLong(1, bookId);
                ps.setLong(2, auth.authorId);
                ps.setBoolean(3, auth.isPrimary);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void setParams(PreparedStatement ps, Book b) throws SQLException {
        ps.setString(1, b.getTitle());
        ps.setString(2, b.getPublisher());
        ps.setObject(3, b.getPublicationYear());
        ps.setString(4, b.getIsbn());
        ps.setObject(5, b.getCategoryId());
        ps.setString(6, b.getCoverImage());
        ps.setString(7, b.getDescription());
        ps.setInt(8, b.getStock());
        if (b.getBookId() == null)
            ps.setInt(9, b.getStock());
        else
            ps.setInt(9, b.getAvailableStock());
    }

    private Book mapRow(ResultSet rs) throws SQLException {
        Book b = new Book();
        b.setBookId(rs.getLong("book_id"));
        b.setTitle(rs.getString("title"));
        b.setPublisher(rs.getString("publisher"));
        b.setPublicationYear(rs.getInt("publication_year"));
        b.setIsbn(rs.getString("isbn"));
        b.setCategoryId(rs.getLong("category_id"));
        b.setCoverImage(rs.getString("cover_image"));
        b.setDescription(rs.getString("description"));
        b.setStock(rs.getInt("stock"));
        b.setAvailableStock(rs.getInt("available_stock"));

        String authors = rs.getString("authors_display");
        if (authors != null)
            b.setAuthors(Arrays.asList(authors.split(", ")));

        return b;
    }

    private void rollback(Connection c) {
        if (c != null)
            try {
                c.rollback();
            } catch (Exception e) {
            }
    }

    private void close(Connection c) {
        if (c != null)
            try {
                c.setAutoCommit(true);
                c.close();
            } catch (Exception e) {
            }
    }

    @Override
    public void save(Book entity) {
        throw new UnsupportedOperationException("Use save(book, authors)");
    }

    @Override
    public void update(Book entity) {
        throw new UnsupportedOperationException("Use update(book, authors)");
    }

    @Override
    public boolean existsById(Long id) {
        return findById(id) != null;
    }

    @Override
    public List<Book> findAll() {
        return findAll(0, 100, null, null, null);
    }
}