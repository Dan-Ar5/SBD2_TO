package com.library.loans.repository;

import com.library.loans.model.Loan;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ILoanRepository {

    /**
     * Devuelve el préstamo activo de un libro si existe
     */
    Optional<Loan> getActiveLoanByBookId(long bookId);

    /**
     * Devuelve un préstamo por su ID
     */
    Optional<Loan> getLoanById(long loanId);

    /**
     * Inserta un nuevo préstamo en la base de datos
     */
    boolean insertLoan(Loan loan);

    /**
     * Actualiza el estado de un préstamo (ej. ACTIVE -> RETURNED)
     */
    boolean updateLoanStatus(long loanId, String newStatus, LocalDateTime returnDate);

    /**
     * Incrementa los strikes de un usuario y devuelve el total
     */
    int incrementStrikes(long userId);

    /**
     * Devuelve todos los préstamos de un usuario, opcionalmente filtrando por estado
     */
    List<Loan> getLoansByUser(long userId, String status);

    boolean updateDueDate(long loanId, LocalDateTime newDueDate);
}
