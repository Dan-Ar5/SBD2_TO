package com.library.loans.service;

import com.library.loans.model.Loan;
import com.library.loans.model.Suspension;

import com.library.loans.repository.ILoanRepository;
import com.library.loans.repository.ISuspensionRepository;

import com.library.common.exception.DataAccessException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class LoanService {

    private final ILoanRepository loanRepo;
    private final ISuspensionRepository suspensionRepo;

    // Constructor recibiendo interfaces (inyección de dependencias)
    public LoanService(ILoanRepository loanRepo, ISuspensionRepository suspensionRepo) {
        this.loanRepo = loanRepo;
        this.suspensionRepo = suspensionRepo;
    }

    // ------------------ CREATE LOAN ------------------
    public String createLoan(long userId, long bookId) {
        try {
            // 1. Validar suspensión activa
            Optional<Suspension> suspension = suspensionRepo.getActiveSuspensionByUserId(userId);
            if (suspension.isPresent()) {
                return "Usuario sancionado. No puede realizar préstamos.";
            }

            // 2. Validar si el libro está prestado
            Optional<Loan> activeLoan = loanRepo.getActiveLoanByBookId(bookId);
            if (activeLoan.isPresent()) {
                return "El libro ya está prestado.";
            }

            // 3. Crear préstamo
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime dueDate = now.plusDays(7);

            Loan loan = new Loan();
            loan.setUserId(userId);
            loan.setBookId(bookId);
            loan.setCheckoutDate(now);
            loan.setDueDate(dueDate);
            loan.setStatus("ACTIVE");

            boolean inserted = loanRepo.insertLoan(loan);

            return inserted
                ? "Préstamo registrado correctamente."
                : "Error al registrar préstamo.";

        } catch (Exception e) {
            throw new DataAccessException("Error en createLoan", e);
        }
    }

    // ------------------ RETURN LOAN ------------------
    public String returnLoan(long loanId) {
        try {
            Optional<Loan> optLoan = loanRepo.getLoanById(loanId);
            if (optLoan.isEmpty()) return "Préstamo no encontrado";

            Loan loan = optLoan.get();

            if (!"ACTIVE".equals(loan.getStatus())) {
                return "El préstamo ya fue devuelto.";
            }

            LocalDateTime now = LocalDateTime.now();
            boolean isLate = now.isAfter(loan.getDueDate());

            // Marcar como devuelto
            loanRepo.updateLoanStatus(loanId, "RETURNED", now);

            if (isLate) {
                int strikes = loanRepo.incrementStrikes(loan.getUserId());

                if (strikes >= 3) {
                    suspensionRepo.insertSuspension(
                        loan.getUserId(),
                        1,  // admin_id por defecto
                        "Acumulación de 3 retrasos",
                        now,
                        now.plusDays(7),
                        true
                    );

                    return "Préstamo devuelto con retraso. Usuario suspendido por 7 días.";
                }

                return "Préstamo devuelto con retraso. Strike registrado.";
            }

            return "Préstamo devuelto correctamente.";

        } catch (Exception e) {
            throw new DataAccessException("Error al devolver préstamo", e);
        }
    }

    // ------------------ CHECK AVAILABILITY ------------------
    public boolean isBookAvailable(long bookId) {
        return loanRepo.getActiveLoanByBookId(bookId).isEmpty();
    }

    // ------------------ GET LOANS BY USER ------------------
    public List<Loan> getLoansByUser(long userId, String status) {
        return loanRepo.getLoansByUser(userId, status);
    }

    public String renewLoan(long loanId) {
        try {
            Optional<Loan> optLoan = loanRepo.getLoanById(loanId);
            if (optLoan.isEmpty()) return "Préstamo no encontrado.";

            Loan loan = optLoan.get();

            if (!"ACTIVE".equals(loan.getStatus())) {
                return "Solo se pueden renovar préstamos activos.";
            }

            LocalDateTime now = LocalDateTime.now();
            if (now.isAfter(loan.getDueDate())) {
                return "No se puede renovar un préstamo vencido.";
            }

            // Aquí más adelante podrías validar reservas del libro

            LocalDateTime newDueDate = loan.getDueDate().plusDays(7);
            boolean updated = loanRepo.updateDueDate(loanId, newDueDate);

            return updated
                ? "Préstamo renovado hasta " + newDueDate
                : "Error al renovar préstamo.";

        } catch (Exception e) {
            throw new DataAccessException("Error al renovar préstamo", e);
        }
    }
}
