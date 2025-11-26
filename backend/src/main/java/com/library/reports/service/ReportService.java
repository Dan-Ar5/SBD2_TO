package com.library.reports.service;

import java.util.List;

import com.library.reports.dto.BookReportDTO;
import com.library.reports.dto.UserReportDTO;
import com.library.reports.dto.StatsReportDTO;
import com.library.reports.repository.ReportRepository;

public class ReportService {

    private final ReportRepository repository;

    public ReportService() {
        this.repository = new ReportRepository();
    }

    // Libros más prestados
    public List<BookReportDTO> getTopBorrowedBooks(int limit) {
        return repository.fetchTopBorrowedBooks(limit);
    }

    // Usuarios más activos
    public List<UserReportDTO> getMostActiveUsers(int limit) {
        return repository.fetchMostActiveUsers(limit);
    }

    // Estadísticas por categoría
    public List<StatsReportDTO> getStatsByCategory() {
        return repository.fetchStatsByCategory();
    }
}
