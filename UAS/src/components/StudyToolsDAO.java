package components;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudyToolsDAO {

    public record GrammarTip(int id, String title, String content, int orderIndex) {
    }

    public record MistakeEntry(int id, String wrongSentence, String correctSentence, int orderIndex) {
    }

    public record WordEntry(int id, String word, String meaning, int orderIndex) {
    }

    public record SpeakPhrase(int id, String phrase, String translation, int orderIndex) {
    }

    public List<GrammarTip> getGrammarTips() throws SQLException {
        List<GrammarTip> list = new ArrayList<>();
        String sql = "SELECT id, title, content, order_index FROM grammar_tips ORDER BY order_index ASC, id ASC";
        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new GrammarTip(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("content"),
                        rs.getInt("order_index")));
            }
        }
        return list;
    }

    public List<MistakeEntry> getMistakes() throws SQLException {
        List<MistakeEntry> list = new ArrayList<>();
        String sql = "SELECT id, wrong_sentence, correct_sentence, order_index FROM mistake_book ORDER BY order_index ASC, id ASC";
        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new MistakeEntry(
                        rs.getInt("id"),
                        rs.getString("wrong_sentence"),
                        rs.getString("correct_sentence"),
                        rs.getInt("order_index")));
            }
        }
        return list;
    }

    public List<WordEntry> getWordBank() throws SQLException {
        List<WordEntry> list = new ArrayList<>();
        String sql = "SELECT id, word, meaning, order_index FROM word_bank ORDER BY order_index ASC, id ASC";
        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new WordEntry(
                        rs.getInt("id"),
                        rs.getString("word"),
                        rs.getString("meaning"),
                        rs.getInt("order_index")));
            }
        }
        return list;
    }

    public List<SpeakPhrase> getSpeakPhrases() throws SQLException {
        List<SpeakPhrase> list = new ArrayList<>();
        String sql = "SELECT id, phrase, translation, order_index FROM speak_listen ORDER BY order_index ASC, id ASC";
        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new SpeakPhrase(
                        rs.getInt("id"),
                        rs.getString("phrase"),
                        rs.getString("translation"),
                        rs.getInt("order_index")));
            }
        }
        return list;
    }
}
