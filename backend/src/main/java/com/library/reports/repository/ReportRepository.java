package com.library.reports.repository;

import com.library.common.db.DBConnection;
import com.library.reports.dto.BookReportDTO;
import com.library.reports.dto.UserReportDTO;
import com.library.reports.dto.StatsReportDTO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ReportRepository {

    // 1. Libros más prestados
    public List<BookReportDTO> getTopBooks(int limit) {
        List<BookReportDTO> books = new ArrayList<>();
        String sql = """
                SELECT b.book_id, b.title, COUNT(l.loan_id) AS times_borrowed
                FROM books b
                JOIN loans l ON b.book_id = l.book_id
                GROUP BY b.book_id, b.title
                ORDER BY times_borrowed DESC
                LIMIT ?
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, limit);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                BookReportDTO dto = new BookReportDTO(
                        rs.getLong("book_id"),
                        rs.getString("title"),
                        rs.getInt("times_borrowed")
                );
                books.add(dto);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return books;
    }

    // 2. Usuarios más activos
    public List<UserReportDTO> getTopUsers(int limit) {
        List<UserReportDTO> users = new ArrayList<>();
        String sql = """
                SELECT u.user_id, CONCAT(u.first_name, ' ', u.last_name) AS full_name,
                       COUNT(l.loan_id) AS loans_count
                FROM users u
                JOIN loans l ON u.user_id = l.user_id
                GROUP BY u.user_id, u.first_name, u.last_name
                ORDER BY loans_count DESC
                LIMIT ?
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, limit);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                UserReportDTO dto = new UserReportDTO(
                        rs.getLong("user_id"),
                        rs.getString("full_name"),
                        rs.getInt("loans_count")
                );
                users.add(dto);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return users;
    }

    // 3. Estadísticas por categoría
    public List<StatsReportDTO> getStatsByCategory() {
        List<StatsReportDTO> stats = new ArrayList<>();
        String sql = """
                SELECT c.category_id, c.name, COUNT(l.loan_id) AS total_loans
                FROM categories c
                LEFT JOIN books b ON c.category_id = b.category_id
                LEFT JOIN loans l ON b.book_id = l.book_id
                GROUP BY c.category_id, c.name
                ORDER BY total_loans DESC
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                StatsReportDTO dto = new StatsReportDTO(
                        rs.getLong("category_id"),
                        rs.getString("name"),
                        rs.getInt("total_loans")
                );
                stats.add(dto);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return stats;
    }

}
