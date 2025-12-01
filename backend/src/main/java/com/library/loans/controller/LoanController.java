package com.library.loans.controller;

import com.library.auth.security.AuthMiddleware;
import com.library.common.http.ApiResponse;
import com.library.common.http.JsonUtil;
import com.library.loans.model.Loan;
import com.library.loans.model.Suspension;
import com.library.loans.repository.SuspensionRepository;
import com.library.loans.service.LoanService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class LoanController implements HttpHandler {

    private final LoanService loanService;
    private final SuspensionRepository suspensionRepo;
    private final AuthMiddleware authMiddleware;

    public LoanController(LoanService loanService, SuspensionRepository suspensionRepo, AuthMiddleware authMiddleware) {
        this.loanService = loanService;
        this.suspensionRepo = suspensionRepo;
        this.authMiddleware = authMiddleware;
    }

    @Override
    public void handle(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        String contextPath = ex.getHttpContext().getPath(); // "/api/loans"
        String relativePath = path.substring(contextPath.length());
        String method = ex.getRequestMethod();

        switch (relativePath) {
            // PRÉSTAMOS
            case "/request":
                if ("POST".equals(method)) requestLoan(ex);
                else JsonUtil.sendError(ex, "Método no permitido", 405);
                break;

            case "/return":
                if ("PUT".equals(method)) returnLoan(ex);
                else JsonUtil.sendError(ex, "Método no permitido", 405);
                break;
            
            case "/renew":
                if ("PUT".equals(method)) renewLoan(ex);
                else JsonUtil.sendError(ex, "Método no permitido", 405);
                break;
            // SUSPENSIONES
            case "/suspensions/manual":
                if ("POST".equals(method)) createManualSuspension(ex);
                else JsonUtil.sendError(ex, "Método no permitido", 405);
                break;

            default:
                // rutas dinámicas
                if (relativePath.startsWith("/user/") && "GET".equals(method)) {
                    long userId = Long.parseLong(relativePath.replace("/user/", ""));
                    getLoansByUser(ex, userId);
                } else if (relativePath.startsWith("/check-availability/") && "GET".equals(method)) {
                    long bookId = Long.parseLong(relativePath.replace("/check-availability/", ""));
                    checkBookAvailability(ex, bookId);
                } else if (relativePath.startsWith("/suspensions/user/") && "GET".equals(method)) {
                    long userId = Long.parseLong(relativePath.replace("/suspensions/user/", ""));
                    getActiveSuspension(ex, userId);
                } else {
                    JsonUtil.sendError(ex, "Endpoint no encontrado", 404);
                }
                break;
        }
    }

    // ================== PRÉSTAMOS ==================
    private void requestLoan(HttpExchange ex) throws IOException {
        Map<String, Object> requestBody = JsonUtil.readJson(ex, Map.class);
        long userId = ((Number) requestBody.get("user_id")).longValue();
        long bookId = ((Number) requestBody.get("book_id")).longValue();

        String result = loanService.createLoan(userId, bookId);
        JsonUtil.sendResponse(ex, ApiResponse.success(result, null, 200));
    }

    private void returnLoan(HttpExchange ex) throws IOException {
        String query = ex.getRequestURI().getQuery();
        if (query == null || !query.contains("id=")) {
            JsonUtil.sendError(ex, "Falta parámetro id", 400);
            return;
        }

        long loanId = Long.parseLong(query.replace("id=", ""));
        String result = loanService.returnLoan(loanId);
        JsonUtil.sendResponse(ex, ApiResponse.success(result, null, 200));
    }

    private void getLoansByUser(HttpExchange ex, long userId) throws IOException {
        List<Loan> loans = loanService.getLoansByUser(userId, null);
        JsonUtil.sendResponse(ex, ApiResponse.success("Historial de préstamos", loans, 200));
    }

    private void checkBookAvailability(HttpExchange ex, long bookId) throws IOException {
        boolean available = loanService.isBookAvailable(bookId);
        JsonUtil.sendResponse(
            ex,
            ApiResponse.success("Disponibilidad consultada",
                Map.of("book_id", bookId, "available", available),
                200)
        );
    }

    // ================== SUSPENSIONES ==================
    private void getActiveSuspension(HttpExchange ex, long userId) throws IOException {
        Optional<Suspension> suspension = suspensionRepo.getActiveSuspensionByUserId(userId);

        if (suspension.isPresent()) {
            JsonUtil.sendResponse(
                ex,
                ApiResponse.success("Suspensión activa encontrada", suspension.get(), 200)
            );
        } else {
            JsonUtil.sendResponse(
                ex,
                ApiResponse.success("Sin sanciones activas", null, 200)
            );
        }
    }

    private void createManualSuspension(HttpExchange ex) throws IOException {
        Map<String, Object> body = JsonUtil.readJson(ex, Map.class);

        long userId = ((Number) body.get("user_id")).longValue();
        long adminId = ((Number) body.get("admin_id")).longValue();
        String reason = body.get("reason").toString();
        LocalDateTime startDate = LocalDateTime.parse(body.get("start_date").toString());
        LocalDateTime endDate = LocalDateTime.parse(body.get("end_date").toString());

        boolean inserted = suspensionRepo.insertSuspension(
            userId, adminId, reason, startDate, endDate, true
        );

        if (inserted) {
            JsonUtil.sendResponse(
                ex,
                ApiResponse.success("Suspensión aplicada correctamente", null, 201)
            );
        } else {
            JsonUtil.sendError(ex, "Error al aplicar suspensión", 500);
        }
    }

    private void renewLoan(HttpExchange ex) throws IOException {
    String query = ex.getRequestURI().getQuery();
    if (query == null || !query.contains("id=")) {
        JsonUtil.sendError(ex, "Falta parámetro id", 400);
        return;
    }

    long loanId = Long.parseLong(query.replace("id=", ""));
    String result = loanService.renewLoan(loanId);
    JsonUtil.sendResponse(ex, ApiResponse.success(result, null, 200));
}


}
