package com.library.loans.controller;

import com.library.common.http.ApiResponse;
import com.library.common.http.JsonUtil;
import com.library.loans.model.Suspension;
import com.library.loans.repository.SuspensionRepository;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

public class SuspensionController implements HttpHandler {

    private final SuspensionRepository suspensionRepo;

    public SuspensionController(SuspensionRepository suspensionRepo) {
        this.suspensionRepo = suspensionRepo;
    }

    @Override
    public void handle(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        String method = ex.getRequestMethod();

        if (path.startsWith("/api/suspensions/user/") && method.equals("GET")) {
            long userId = Long.parseLong(path.replace("/api/suspensions/user/", ""));
            getActiveSuspension(ex, userId);

        } else if (path.equals("/api/suspensions/manual") && method.equals("POST")) {
            createManualSuspension(ex);

        } else {
            JsonUtil.sendError(ex, "Ruta no encontrada", 404);
        }
    }

    /**
     * GET /api/suspensions/user/{userId}
     * Devuelve la suspensión activa de un usuario (si existe)
     */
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

    /**
     * POST /api/suspensions/manual
     * Crea una suspensión manualmente
     */
    private void createManualSuspension(HttpExchange ex) throws IOException {
        Map<String, Object> body = JsonUtil.readJson(ex, Map.class);

        long userId = Long.parseLong(body.get("user_id").toString());
        long adminId = Long.parseLong(body.get("admin_id").toString());
        String reason = body.get("reason").toString();

        LocalDateTime startDate = LocalDateTime.parse(body.get("start_date").toString());
        LocalDateTime endDate = LocalDateTime.parse(body.get("end_date").toString());

        boolean inserted = suspensionRepo.insertSuspension(
            userId,
            adminId,
            reason,
            startDate,
            endDate,
            true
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
}
