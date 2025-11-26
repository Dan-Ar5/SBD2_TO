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

    public List<BookReportDTO> getTopBooks(int limit) {
        List<BookReportDTO> books = new ArrayList<>();
        String sql = "SELECT b.title, b.author, COUNT(l.loan_id) AS total_loans " +
                     "FROM books b JOIN loans l ON b.book_id = l.book_id " +
                     "GROUP BY b.book_id ORDER BY total_loans DESC LIMIT ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                books.add(new BookReportDTO(
                    rs.getString("title"),
                    rs.getString("author"),
                    rs.getLong("total_loans")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return books;
    }

    public List<UserReportDTO> getTopUsers(int limit) {
        List<UserReportDTO> users = new ArrayList<>();
        String sql = "SELECT u.first_name, u.last_name, COUNT(l.loan_id) AS total_loans " +
                     "FROM users u JOIN loans l ON u.user_id = l.user_id " +
                     "GROUP BY u.user_id ORDER BY total_loans DESC LIMIT ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                users.add(new UserReportDTO(
                    rs.getString("first_name"),
                    rs.getString("last_name"),
                    rs.getLong("total_loans")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return users;
    }

    public List<StatsReportDTO> getStatsByCategory() {
        List<StatsReportDTO> stats = new ArrayList<>();
        String sql = "SELECT c.name AS category, COUNT(b.book_id) AS total_books, COUNT(l.loan_id) AS total_loans " +
                     "FROM categories c " +
                     "LEFT JOIN books b ON c.category_id = b.category_id " +
                     "LEFT JOIN loans l ON b.book_id = l.book_id " +
                     "GROUP BY c.category_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                stats.add(new StatsReportDTO(
                    rs.getString("category"),
                    rs.getLong("total_books"),
                    rs.getLong("total_loans")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return stats;
    }
}
