package com.library.notifications.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.library.notifications.model.Notification;
import com.library.common.db.DBConnection;

public class NotificationRepository {

    // Create a notification
    public void save(Notification notification) {
        String query = "INSERT INTO notifications (user_id, type, title, message, is_read, sent_at) VALUES (?, ?, ?, ?, ?, NOW())";
        Connection con = DBConnection.getConnection();
        try (PreparedStatement ps = con.prepareStatement(query, PreparedStatement.RETURN_GENERATED_KEYS)) {
            if (notification.getUserId() != null) {
                ps.setLong(1, notification.getUserId());
            } else {
                ps.setNull(1, java.sql.Types.BIGINT);
            }
            ps.setString(2, notification.getType());
            ps.setString(3, notification.getTitle());
            ps.setString(4, notification.getMessage());
            ps.setBoolean(5, notification.isRead());
            
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    notification.setNotificationId(rs.getLong(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error saving notification", e);
        }
    }

    // Find notification by ID
    public Notification findById(long notificationId) {
        String query = "SELECT * FROM notifications WHERE notification_id = ? LIMIT 1";
        Connection con = DBConnection.getConnection();
        try (PreparedStatement ps = con.prepareStatement(query)) {
            ps.setLong(1, notificationId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToNotification(rs);
                } else {
                    return null;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching notification by ID", e);
        }
    }

    // Find notifications by user ID
    public List<Notification> findByUserId(long userId) {
        List<Notification> notifications = new ArrayList<>();
        String query = "SELECT * FROM notifications WHERE user_id = ? ORDER BY sent_at DESC";
        Connection con = DBConnection.getConnection();
        
        try (PreparedStatement ps = con.prepareStatement(query)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    notifications.add(mapResultSetToNotification(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching notifications by user ID", e);
        }
        return notifications;
    }

    // Find unread notifications by user ID
    public List<Notification> findUnreadByUserId(long userId) {
        List<Notification> notifications = new ArrayList<>();
        String query = "SELECT * FROM notifications WHERE user_id = ? AND is_read = FALSE ORDER BY sent_at DESC";
        Connection con = DBConnection.getConnection();
        
        try (PreparedStatement ps = con.prepareStatement(query)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    notifications.add(mapResultSetToNotification(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching unread notifications", e);
        }
        return notifications;
    }

    // Find all general notifications (user_id is null)
    public List<Notification> findGeneralNotifications() {
        List<Notification> notifications = new ArrayList<>();
        String query = "SELECT * FROM notifications WHERE user_id IS NULL ORDER BY sent_at DESC";
        Connection con = DBConnection.getConnection();
        
        try (PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                notifications.add(mapResultSetToNotification(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching general notifications", e);
        }
        return notifications;
    }

    // Mark notification as read
    public void markAsRead(long notificationId) {
        String query = "UPDATE notifications SET is_read = TRUE WHERE notification_id = ?";
        Connection con = DBConnection.getConnection();
        try (PreparedStatement ps = con.prepareStatement(query)) {
            ps.setLong(1, notificationId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error marking notification as read", e);
        }
    }

    // Mark all notifications as read for a user
    public void markAllAsReadForUser(long userId) {
        String query = "UPDATE notifications SET is_read = TRUE WHERE user_id = ? AND is_read = FALSE";
        Connection con = DBConnection.getConnection();
        try (PreparedStatement ps = con.prepareStatement(query)) {
            ps.setLong(1, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error marking all notifications as read", e);
        }
    }

    // Delete notification
    public void delete(long notificationId) {
        String query = "DELETE FROM notifications WHERE notification_id = ?";
        Connection con = DBConnection.getConnection();
        try (PreparedStatement ps = con.prepareStatement(query)) {
            ps.setLong(1, notificationId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting notification", e);
        }
    }

    // Filter notifications
    public List<Notification> filter(Long userId, String type, Boolean isRead) {
        List<Notification> notifications = new ArrayList<>();
        StringBuilder queryBuilder = new StringBuilder("SELECT * FROM notifications WHERE 1=1");
        
        if (userId != null) {
            queryBuilder.append(" AND user_id = ?");
        }
        if (type != null && !type.isEmpty()) {
            queryBuilder.append(" AND type = ?");
        }
        if (isRead != null) {
            queryBuilder.append(" AND is_read = ?");
        }
        
        queryBuilder.append(" ORDER BY sent_at DESC");
        String query = queryBuilder.toString();
        Connection con = DBConnection.getConnection();
        
        try (PreparedStatement ps = con.prepareStatement(query)) {
            int paramIndex = 1;
            if (userId != null) {
                ps.setLong(paramIndex++, userId);
            }
            if (type != null && !type.isEmpty()) {
                ps.setString(paramIndex++, type);
            }
            if (isRead != null) {
                ps.setBoolean(paramIndex++, isRead);
            }
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    notifications.add(mapResultSetToNotification(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error filtering notifications", e);
        }
        return notifications;
    }

    // Count unread notifications for a user
    public long countUnreadByUserId(long userId) {
        String query = "SELECT COUNT(*) FROM notifications WHERE user_id = ? AND is_read = FALSE";
        Connection con = DBConnection.getConnection();
        
        try (PreparedStatement ps = con.prepareStatement(query)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error counting unread notifications", e);
        }
        return 0;
    }

    // Get all notifications with pagination
    public List<Notification> findAll(int offset, int limit, String sortBy, String sortDir) {
        List<Notification> notifications = new ArrayList<>();
        
        // Validar columnas permitidas para ordenamiento
        String validColumn = "notification_id"; // Default
        switch (sortBy.toLowerCase()) {
            case "type":
            case "title":
            case "is_read":
            case "sent_at":
            case "user_id":
                validColumn = sortBy;
                break;
        }
        
        // Validar dirección de ordenamiento
        String validDirection = sortDir.equalsIgnoreCase("desc") ? "DESC" : "ASC";
        
        String query = String.format("SELECT * FROM notifications ORDER BY %s %s LIMIT ? OFFSET ?", validColumn, validDirection);
        Connection con = DBConnection.getConnection();
        
        try (PreparedStatement ps = con.prepareStatement(query)) {
            ps.setInt(1, limit);
            ps.setInt(2, offset);
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    notifications.add(mapResultSetToNotification(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching notifications with pagination", e);
        }
        return notifications;
    }

    // Count all notifications
    public long countAll() {
        String query = "SELECT COUNT(*) FROM notifications";
        Connection con = DBConnection.getConnection();
        
        try (PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error counting notifications", e);
        }
        return 0;
    }

    // Helper method to map ResultSet to Notification
    private Notification mapResultSetToNotification(ResultSet rs) throws SQLException {
        Notification notification = new Notification();
        notification.setNotificationId(rs.getLong("notification_id"));
        
        long userId = rs.getLong("user_id");
        if (rs.wasNull()) {
            notification.setUserId(null);
        } else {
            notification.setUserId(userId);
        }
        
        notification.setType(rs.getString("type"));
        notification.setTitle(rs.getString("title"));
        notification.setMessage(rs.getString("message"));
        notification.setRead(rs.getBoolean("is_read"));
        notification.setSentAt(rs.getString("sent_at"));
        
        return notification;
    }
}