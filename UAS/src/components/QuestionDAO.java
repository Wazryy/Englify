package components;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class QuestionDAO {

    public List<Question> findByLesson(int lessonId) throws SQLException {
        List<Question> list = new ArrayList<>();
        String sql = """
                SELECT id, lesson_id, question_text, option_a, option_b, option_c, option_d,
                       correct_option, order_index
                FROM questions
                WHERE lesson_id = ?
                ORDER BY order_index ASC, id ASC
                """;
        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, lessonId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public Question create(Question q) throws SQLException {
        String sql = """
                INSERT INTO questions (lesson_id, question_text, option_a, option_b, option_c, option_d,
                                       correct_option, order_index)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                RETURNING id, lesson_id, question_text, option_a, option_b, option_c, option_d,
                          correct_option, order_index
                """;
        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, q.getLessonId());
            ps.setString(2, q.getQuestionText().trim());
            ps.setString(3, q.getOptionA().trim());
            ps.setString(4, q.getOptionB().trim());
            ps.setString(5, q.getOptionC().trim());
            ps.setString(6, q.getOptionD().trim());
            ps.setInt(7, q.getCorrectOption());
            ps.setInt(8, q.getOrderIndex());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        throw new SQLException("Gagal menambahkan soal baru.");
    }

    public void update(Question q) throws SQLException {
        String sql = """
                UPDATE questions
                SET lesson_id = ?, question_text = ?, option_a = ?, option_b = ?,
                    option_c = ?, option_d = ?, correct_option = ?, order_index = ?
                WHERE id = ?
                """;
        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, q.getLessonId());
            ps.setString(2, q.getQuestionText().trim());
            ps.setString(3, q.getOptionA().trim());
            ps.setString(4, q.getOptionB().trim());
            ps.setString(5, q.getOptionC().trim());
            ps.setString(6, q.getOptionD().trim());
            ps.setInt(7, q.getCorrectOption());
            ps.setInt(8, q.getOrderIndex());
            ps.setInt(9, q.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM questions WHERE id = ?";
        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private Question mapRow(ResultSet rs) throws SQLException {
        return new Question(
                rs.getInt("id"),
                rs.getInt("lesson_id"),
                rs.getString("question_text"),
                rs.getString("option_a"),
                rs.getString("option_b"),
                rs.getString("option_c"),
                rs.getString("option_d"),
                rs.getInt("correct_option"),
                rs.getInt("order_index"));
    }
}
