package com.library.loans.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import com.library.common.db.DBConnection;
import com.library.common.exception.DataAccessException;
import com.library.loans.dto.LoanDTO;
import com.library.loans.model.Loan;
import com.library.loans.model.LoanStatus;

public class LoanRepository implements ILoanRepository {

    private static final String FIND_DTO_BY_USER = """
                SELECT l.loan_id, l.checkout_date, l.due_date, l.return_date, l.status, b.title
                FROM loans l
                JOIN books b ON l.book_id = b.book_id
                WHERE l.user_id = ?
                ORDER BY l.checkout_date DESC
            """;

    @Override
    public void save(Loan entity) {
        throw new UnsupportedOperationException("Guardar préstamo no implementado aún.");
    }

    @Override
    public void update(Loan entity) {
        throw new UnsupportedOperationException("Actualizar préstamo no implementado aún.");
    }

    @Override
    public void delete(Long id) {
        throw new UnsupportedOperationException("Borrar préstamo no implementado aún.");
    }

    @Override
    public List<Loan> findOverdueLoans() {
        // Implementación futura
        return new ArrayList<>();
    }

    @Override
    public List<LoanDTO> findByUserId(long userId) {
        List<LoanDTO> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(FIND_DTO_BY_USER)) {

            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LoanDTO dto = new LoanDTO();
                    dto.loanId = rs.getLong("loan_id");
                    dto.bookTitle = rs.getString("title");
                    dto.checkoutDate = rs.getTimestamp("checkout_date").toLocalDateTime();
                    dto.dueDate = rs.getTimestamp("due_date").toLocalDateTime();

                    Timestamp retDate = rs.getTimestamp("return_date");
                    if (retDate != null)
                        dto.returnDate = retDate.toLocalDateTime();

                    dto.status = LoanStatus.valueOf(rs.getString("status"));
                    list.add(dto);
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error obteniendo historial de préstamos", e);
        }
        return list;
    }

    @Override
    public Loan findById(Long id) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean existsById(Long id) {
        return findById(id) != null;
    }

    @Override
    public List<Loan> findAll() {
        throw new UnsupportedOperationException("FindAll no implementado.");
    }

    @Override
    public List<Loan> findAll(int offset, int limit) {
        throw new UnsupportedOperationException("Paginación no implementada.");
    }

    @Override
    public List<Loan> findAll(int offset, int limit, String sortBy, String sortDirection) {
        throw new UnsupportedOperationException("Paginación no implementada.");
    }

    @Override
    public List<Loan> findAll(int offset, int limit, String sortBy, String sortDirection, String search) {
        throw new UnsupportedOperationException("Búsqueda no implementada.");
    }

    @Override
    public long countAll() {
        return 0;
    }

    @Override
    public long countAll(String search) {
        return 0;
    }

    // private Loan mapRowToLoan(ResultSet rs) throws SQLException {
    // Loan loan = new Loan();
    // loan.setLoanId(rs.getLong("loan_id"));
    // loan.setUserId(rs.getLong("user_id"));
    // loan.setBookId(rs.getLong("book_id"));
    // loan.setCheckoutDate(rs.getTimestamp("checkout_date").toLocalDateTime());
    // loan.setDueDate(rs.getTimestamp("due_date").toLocalDateTime());

    // Timestamp retDate = rs.getTimestamp("return_date");
    // if (retDate != null) loan.setReturnDate(retDate.toLocalDateTime());

    // loan.setStatus(LoanStatus.valueOf(rs.getString("status")));
    // return loan;
    // }
}