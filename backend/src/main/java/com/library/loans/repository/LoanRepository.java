package com.library.loans.repository;

import com.library.loans.model.Loan;
import com.library.common.db.DBConnection;
import com.library.common.exception.DataAccessException;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LoanRepository implements ILoanRepository {

    private final Connection connection;

    public LoanRepository() throws SQLException {
        this.connection = DBConnection.getConnection();
    }

    @Override
    public Optional<Loan> getActiveLoanByBookId(long bookId) {
        String sql = "SELECT * FROM loans WHERE book_id = ? AND status = 'ACTIVE'";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, bookId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(extractLoanFromResultSet(rs));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error al buscar préstamo activo por ID de libro", e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<Loan> getLoanById(long loanId) {
        String sql = "SELECT * FROM loans WHERE loan_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, loanId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(extractLoanFromResultSet(rs));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error al buscar préstamo por ID", e);
        }
        return Optional.empty();
    }

    @Override
    public boolean insertLoan(Loan loan) {
        String sql = "INSERT INTO loans (user_id, book_id, checkout_date, due_date, status) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, loan.getUserId());
            stmt.setLong(2, loan.getBookId());
            stmt.setTimestamp(3, Timestamp.valueOf(loan.getCheckoutDate()));
            stmt.setTimestamp(4, Timestamp.valueOf(loan.getDueDate()));
            stmt.setString(5, loan.getStatus());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Error al insertar préstamo", e);
        }
    }

    @Override
    public boolean updateLoanStatus(long loanId, String newStatus, LocalDateTime returnDate) {
        String sql = "UPDATE loans SET status = ?, return_date = ? WHERE loan_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, newStatus);
            stmt.setTimestamp(2, Timestamp.valueOf(returnDate));
            stmt.setLong(3, loanId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Error al actualizar estado del préstamo", e);
        }
    }

    @Override
    public int incrementStrikes(long userId) {
    String sqlUpdateStrikes = "UPDATE users SET strikes = strikes + 1 WHERE user_id = ?";
    String sqlSelectStrikes = "SELECT strikes FROM users WHERE user_id = ?";
    String sqlSuspendUser = "UPDATE users SET suspended = 1, strikes = 0 WHERE user_id = ?";

    try {
        // Incrementar strikes
        try (PreparedStatement stmt = connection.prepareStatement(sqlUpdateStrikes)) {
            stmt.setLong(1, userId);
            stmt.executeUpdate();
        }

        int currentStrikes = 0;

        // Obtener el nuevo valor de strikes
        try (PreparedStatement stmt = connection.prepareStatement(sqlSelectStrikes)) {
            stmt.setLong(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    currentStrikes = rs.getInt("strikes");
                }
            }
        }

        // Si los strikes son 3 o más, suspender usuario y reiniciar strikes
        if (currentStrikes >= 3) {
            try (PreparedStatement stmt = connection.prepareStatement(sqlSuspendUser)) {
                stmt.setLong(1, userId);
                stmt.executeUpdate();
            }
        }

        return currentStrikes;

    } catch (SQLException e) {
        throw new DataAccessException("Error al incrementar strikes", e);
    }
}


    @Override
public List<Loan> getLoansByUser(long userId, String status) {
    List<Loan> loans = new ArrayList<>();

    String sql = """
        SELECT 
            l.loan_id,
            l.user_id,
            l.book_id,
            l.checkout_date,
            l.due_date,
            l.return_date,
            l.status,
            b.title AS book_title,
            b.publication_year AS book_publication_year
        FROM loans l
        JOIN books b ON l.book_id = b.book_id
        WHERE 1=1
    """;

    if (userId > 0) {
        sql += " AND l.user_id = ?";
    }

    if (status != null && !status.isEmpty()) {
        sql += " AND l.status = ?";
    }

    sql += " ORDER BY l.checkout_date DESC";

    try (PreparedStatement stmt = connection.prepareStatement(sql)) {
        int index = 1;

        if (userId > 0) {
            stmt.setLong(index++, userId);
        }

        if (status != null && !status.isEmpty()) {
            stmt.setString(index++, status);
        }

        try (ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                loans.add(extractLoanFromResultSet(rs));
            }
        }
    } catch (SQLException e) {
        throw new DataAccessException("Error al obtener préstamos del usuario", e);
    }

    return loans;
}



    @Override
    public boolean updateDueDate(long loanId, LocalDateTime newDueDate) {
        String sql = "UPDATE loans SET due_date = ? WHERE loan_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setTimestamp(1, Timestamp.valueOf(newDueDate));
            stmt.setLong(2, loanId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Error al actualizar fecha de vencimiento del préstamo", e);
        }
    }
    
    private Loan extractLoanFromResultSet(ResultSet rs) throws SQLException {
        Loan loan = new Loan();
        loan.setLoanId(rs.getLong("loan_id"));
        loan.setUserId(rs.getLong("user_id"));
        loan.setBookId(rs.getLong("book_id"));
        loan.setCheckoutDate(rs.getTimestamp("checkout_date").toLocalDateTime());
        loan.setDueDate(rs.getTimestamp("due_date").toLocalDateTime());

        Timestamp returnTs = rs.getTimestamp("return_date");
        if (returnTs != null) loan.setReturnDate(returnTs.toLocalDateTime());

        loan.setStatus(rs.getString("status"));

        // Solo establecer estos campos si existen en el ResultSet (cuando se hace JOIN con books)
        try {
            String bookTitle = rs.getString("book_title");
            if (bookTitle != null) {
                loan.setBookTitle(bookTitle);
            }
        } catch (SQLException e) {
            // Campo no existe, ignorar
        }

        try {
            int publicationYear = rs.getInt("book_publication_year");
            if (!rs.wasNull()) {
                loan.setBookPublicationYear(publicationYear);
            }
        } catch (SQLException e) {
            // Campo no existe, ignorar
        }

        return loan;
    }
}
