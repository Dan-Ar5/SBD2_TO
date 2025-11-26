package com.library.reports.controller;

import java.io.IOException;
import java.util.List;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.library.common.http.ApiResponse;
import com.library.common.http.JsonUtil;
import com.library.reports.dto.BookReportDTO;
import com.library.reports.dto.UserReportDTO;
import com.library.reports.dto.StatsReportDTO;
import com.library.reports.service.ReportService;

public class ReportController implements HttpHandler {

    private final ReportService service = new ReportService();

    @Override
    public void handle(HttpExchange ex) throws IOException {
        try {
            String path = ex.getRequestURI().getPath();
            String method = ex.getRequestMethod();

            if ("GET".equals(method) && path.equals("/api/reports/top-books")) {
                getTopBooks(ex);
                return;
            }

            if ("GET".equals(method) && path.equals("/api/reports/top-users")) {
                getTopUsers(ex);
                return;
            }

            if ("GET".equals(method) && path.equals("/api/reports/stats-categories")) {
                getStatsByCategory(ex);
                return;
            }

            JsonUtil.sendError(ex, "Endpoint no encontrado", 404);

        } catch (Exception e) {
            JsonUtil.sendError(ex, e.getMessage(), 400);
        }
    }

    private void getTopBooks(HttpExchange ex) throws IOException {
        List<BookReportDTO> data = service.getTopBorrowedBooks(10); // top 10 libros
        JsonUtil.sendResponse(ex, ApiResponse.success("Top libros más prestados", data, 200));
    }

    private void getTopUsers(HttpExchange ex) throws IOException {
        List<UserReportDTO> data = service.getMostActiveUsers(10); // top 10 usuarios
        JsonUtil.sendResponse(ex, ApiResponse.success("Usuarios más activos", data, 200));
    }

    private void getStatsByCategory(HttpExchange ex) throws IOException {
        List<StatsReportDTO> data = service.getStatsByCategory();
        JsonUtil.sendResponse(ex, ApiResponse.success("Estadísticas por categoría", data, 200));
    }
}
