package components;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LessonDAO {

    public record UnitInfo(int id, String title, String description, String level, int orderIndex) {
    }

    public List<Lesson> findAll() throws SQLException {
        List<Lesson> list = new ArrayList<>();
        String sql = """
                SELECT id, unit_id, title, description, xp_reward, order_index
                FROM lessons
                ORDER BY order_index ASC, id ASC
                """;
        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public Lesson findById(int id) throws SQLException {
        String sql = """
                SELECT id, unit_id, title, description, xp_reward, order_index
                FROM lessons
                WHERE id = ?
                """;
        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public Lesson create(Lesson lesson) throws SQLException {
        int unitId = lesson.getUnitId() > 0 ? lesson.getUnitId() : getDefaultUnitId();
        String sql = """
                INSERT INTO lessons (unit_id, title, description, xp_reward, order_index)
                VALUES (?, ?, ?, ?, ?)
                RETURNING id, unit_id, title, description, xp_reward, order_index
                """;
        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, unitId);
            ps.setString(2, lesson.getTitle().trim());
            ps.setString(3, lesson.getDescription() == null ? "" : lesson.getDescription().trim());
            ps.setInt(4, lesson.getXpReward());
            ps.setInt(5, lesson.getOrderIndex());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        throw new SQLException("Gagal menambahkan pelajaran baru.");
    }

    public void update(Lesson lesson) throws SQLException {
        String sql = """
                UPDATE lessons
                SET unit_id = ?, title = ?, description = ?, xp_reward = ?, order_index = ?
                WHERE id = ?
                """;
        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, lesson.getUnitId());
            ps.setString(2, lesson.getTitle().trim());
            ps.setString(3, lesson.getDescription() == null ? "" : lesson.getDescription().trim());
            ps.setInt(4, lesson.getXpReward());
            ps.setInt(5, lesson.getOrderIndex());
            ps.setInt(6, lesson.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM lessons WHERE id = ?";
        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<String[]> getVocab(int lessonId) throws SQLException {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT word, meaning FROM lesson_vocab WHERE lesson_id = ? ORDER BY id ASC";
        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, lessonId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new String[] { rs.getString("word"), rs.getString("meaning") });
                }
            }
        }
        return list;
    }

    public List<String> getObjectives(int lessonId) throws SQLException {
        List<String> list = new ArrayList<>();
        String sql = "SELECT objective FROM lesson_objectives WHERE lesson_id = ? ORDER BY order_index ASC, id ASC";
        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, lessonId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(rs.getString("objective"));
                }
            }
        }
        return list;
    }

    public List<String> getSentences(int lessonId) throws SQLException {
        List<String> list = new ArrayList<>();
        String sql = "SELECT sentence FROM lesson_sentences WHERE lesson_id = ? ORDER BY order_index ASC, id ASC";
        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, lessonId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(rs.getString("sentence"));
                }
            }
        }
        return list;
    }

    public UnitInfo getUnitInfo(int unitId) throws SQLException {
        String sql = "SELECT id, title, description, level, order_index FROM units WHERE id = ?";
        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, unitId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new UnitInfo(
                            rs.getInt("id"),
                            rs.getString("title"),
                            rs.getString("description"),
                            rs.getString("level"),
                            rs.getInt("order_index"));
                }
            }
        }
        return null;
    }

    public int getDefaultUnitId() throws SQLException {
        String sql = "SELECT id FROM units ORDER BY order_index ASC, id ASC LIMIT 1";
        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("id");
            }
        }
        throw new SQLException("Tidak ada data unit di database. Pastikan schema.sql sudah dijalankan.");
    }

    private Lesson mapRow(ResultSet rs) throws SQLException {
        return new Lesson(
                rs.getInt("id"),
                rs.getInt("unit_id"),
                rs.getString("title"),
                rs.getString("description"),
                rs.getInt("xp_reward"),
                rs.getInt("order_index"));
    }
}
