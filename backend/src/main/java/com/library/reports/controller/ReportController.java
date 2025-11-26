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
import com.library.reports.utils.ReportExporter;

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

            if ("GET".equals(method) && path.equals("/api/reports/export")) {
                exportReport(ex);
                return;
            }

            JsonUtil.sendError(ex, "Endpoint no encontrado", 404);

        } catch (Exception e) {
            JsonUtil.sendError(ex, e.getMessage(), 400);
        }
    }

    private void getTopBooks(HttpExchange ex) throws IOException {
        List<BookReportDTO> data = service.getTopBorrowedBooks(10);
        JsonUtil.sendResponse(ex, ApiResponse.success("Top libros más prestados", data, 200));
    }

    private void getTopUsers(HttpExchange ex) throws IOException {
        List<UserReportDTO> data = service.getMostActiveUsers(10);
        JsonUtil.sendResponse(ex, ApiResponse.success("Usuarios más activos", data, 200));
    }

    private void getStatsByCategory(HttpExchange ex) throws IOException {
        List<StatsReportDTO> data = service.getStatsByCategory();
        JsonUtil.sendResponse(ex, ApiResponse.success("Estadísticas por categoría", data, 200));
    }

    // ================= EXPORTADOR ================= //

    private void exportReport(HttpExchange ex) throws IOException {
        // Leer parámetros de query
        String query = ex.getRequestURI().getQuery(); // ejemplo: type=books&format=pdf
        String type = getQueryParam(query, "type");   // books, users, stats
        String format = getQueryParam(query, "format"); // pdf, excel

        if (type == null || format == null) {
            JsonUtil.sendError(ex, "Parámetros requeridos: type y format", 400);
            return;
        }

        String filePath = "report_" + type + "." + (format.equalsIgnoreCase("pdf") ? "pdf" : "xlsx");

        try {
            switch (type.toLowerCase()) {
                case "books":
                    List<BookReportDTO> books = service.getTopBorrowedBooks(10);
                    if (format.equalsIgnoreCase("pdf")) {
                        ReportExporter.exportBooksToPDF(books, filePath);
                    } else {
                        ReportExporter.exportBooksToExcel(books, filePath);
                    }
                    break;

                case "users":
                    List<UserReportDTO> users = service.getMostActiveUsers(10);
                    if (format.equalsIgnoreCase("pdf")) {
                        ReportExporter.exportUsersToPDF(users, filePath);
                    } else {
                        ReportExporter.exportUsersToExcel(users, filePath);
                    }
                    break;

                case "stats":
                    List<StatsReportDTO> stats = service.getStatsByCategory();
                    if (format.equalsIgnoreCase("pdf")) {
                        ReportExporter.exportStatsToPDF(stats, filePath);
                    } else {
                        ReportExporter.exportStatsToExcel(stats, filePath);
                    }
                    break;

                default:
                    JsonUtil.sendError(ex, "Tipo de reporte no soportado", 400);
                    return;
            }

            JsonUtil.sendResponse(ex, ApiResponse.success("Reporte exportado exitosamente", filePath, 200));

        } catch (Exception e) {
            e.printStackTrace();
            JsonUtil.sendError(ex, "Error al exportar reporte: " + e.getMessage(), 500);
        }
    }

    private String getQueryParam(String query, String key) {
        if (query == null) return null;
        for (String param : query.split("&")) {
            String[] parts = param.split("=");
            if (parts.length == 2 && parts[0].equalsIgnoreCase(key)) {
                return parts[1];
            }
        }
        return null;
    }
}
