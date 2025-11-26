package com.library.reports.service;

import com.library.reports.dto.BookReportDTO;
import com.library.reports.dto.UserReportDTO;
import com.library.reports.dto.StatsReportDTO;
import com.library.reports.repository.ReportRepository;

import java.util.List;

public class ReportService {

    private final ReportRepository repository;

    public ReportService() {
        this.repository = new ReportRepository();
    }

    // Obtener los libros más prestados
    public List<BookReportDTO> getTopBooks(int limit) {
        if (limit <= 0) limit = 10; // Valor por defecto
        return repository.getTopBooks(limit);
    }

    // Obtener los usuarios más activos
    public List<UserReportDTO> getTopUsers(int limit) {
        if (limit <= 0) limit = 10;
        return repository.getTopUsers(limit);
    }

    // Obtener estadísticas por categoría
    public List<StatsReportDTO> getStatsByCategory() {
        return repository.getStatsByCategory();
    }

}
