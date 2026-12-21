package components;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ProgressDAO {

    public void recordCompletion(int userId, int lessonId, int score, int total) throws SQLException {
        String sql = """
                INSERT INTO user_progress (user_id, lesson_id, score, total, completed, completed_at)
                VALUES (?, ?, ?, ?, TRUE, NOW())
                ON CONFLICT (user_id, lesson_id) DO UPDATE SET
                    score = EXCLUDED.score,
                    total = EXCLUDED.total,
                    completed = TRUE,
                    completed_at = NOW()
                """;
        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, lessonId);
            ps.setInt(3, score);
            ps.setInt(4, total);
            ps.executeUpdate();
        }
    }

    public int completedCount(int userId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM user_progress WHERE user_id = ? AND completed = TRUE";
        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    public Set<Integer> getCompletedLessonIds(int userId) throws SQLException {
        Set<Integer> ids = new HashSet<>();
        String sql = "SELECT lesson_id FROM user_progress WHERE user_id = ? AND completed = TRUE";
        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getInt("lesson_id"));
                }
            }
        }
        return ids;
    }

    public List<UserProgress> findRecentByUser(int userId, int limit) throws SQLException {
        List<UserProgress> list = new ArrayList<>();
        String sql = """
                SELECT p.id, p.user_id, p.lesson_id, l.title AS lesson_title,
                       p.score, p.total, p.completed, p.completed_at
                FROM user_progress p
                JOIN lessons l ON l.id = p.lesson_id
                WHERE p.user_id = ?
                ORDER BY p.completed_at DESC, p.id DESC
                LIMIT ?
                """;
        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new UserProgress(
                            rs.getInt("id"),
                            rs.getInt("user_id"),
                            rs.getInt("lesson_id"),
                            rs.getString("lesson_title"),
                            rs.getInt("score"),
                            rs.getInt("total"),
                            rs.getBoolean("completed"),
                            rs.getTimestamp("completed_at")));
                }
            }
        }
        return list;
    }
}
