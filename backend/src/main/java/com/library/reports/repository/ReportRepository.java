package com.library.reports.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import com.library.common.db.DBConnection;
import com.library.reports.dto.BookReportDTO;
import com.library.reports.dto.UserReportDTO;
import com.library.reports.dto.StatsReportDTO;

public class ReportRepository {

    // Libros más prestados
    public List<BookReportDTO> fetchTopBorrowedBooks(int limit) {
        List<BookReportDTO> books = new ArrayList<>();
        String sql = "SELECT b.book_id, b.title, b.author, COUNT(l.loan_id) AS borrow_count " +
                     "FROM books b " +
                     "JOIN loans l ON b.book_id = l.book_id " +
                     "GROUP BY b.book_id, b.title, b.author " +
                     "ORDER BY borrow_count DESC " +
                     "LIMIT ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, limit);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                books.add(new BookReportDTO(
                    rs.getLong("book_id"),
                    rs.getString("title"),
                    rs.getString("author"),
                    rs.getLong("borrow_count")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return books;
    }

    // Usuarios más activos
    public List<UserReportDTO> fetchMostActiveUsers(int limit) {
        List<UserReportDTO> users = new ArrayList<>();
        String sql = "SELECT u.user_id, CONCAT(u.first_name, ' ', u.last_name) AS full_name, COUNT(l.loan_id) AS loans_count " +
                     "FROM users u " +
                     "JOIN loans l ON u.user_id = l.user_id " +
                     "GROUP BY u.user_id, u.first_name, u.last_name " +
                     "ORDER BY loans_count DESC " +
                     "LIMIT ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, limit);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                users.add(new UserReportDTO(
                    rs.getLong("user_id"),
                    rs.getString("full_name"),
                    rs.getLong("loans_count")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return users;
    }

    // Estadísticas por categoría
    public List<StatsReportDTO> fetchStatsByCategory() {
        List<StatsReportDTO> stats = new ArrayList<>();
        String sql = "SELECT c.name AS category, COUNT(l.loan_id) AS total_loans " +
                     "FROM categories c " +
                     "LEFT JOIN books b ON c.category_id = b.category_id " +
                     "LEFT JOIN loans l ON b.book_id = l.book_id " +
                     "GROUP BY c.name";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                stats.add(new StatsReportDTO(
                    rs.getString("category"),
                    rs.getLong("total_loans")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return stats;
    }
}
