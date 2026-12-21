package components;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LessonIntroPage extends JFrame {

    private final LessonDAO lessonDAO = new LessonDAO();
    private Lesson lesson;
    private List<String> objectives = new ArrayList<>();
    private List<String[]> vocab = new ArrayList<>();
    private List<String> sentences = new ArrayList<>();

    public LessonIntroPage() {
        setTitle(AppTheme.APP_NAME + " - Materi Pelajaran");
        setSize(1200, 760);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        loadData();
        setContentPane(new IntroPanel());
    }

    private void loadData() {
        try {
            lesson = Session.activeLesson;
            if (lesson == null) {
                List<Lesson> all = lessonDAO.findAll();
                if (!all.isEmpty()) {
                    lesson = all.get(0);
                    Session.activeLesson = lesson;
                }
            }
            if (lesson != null) {
                objectives = lessonDAO.getObjectives(lesson.getId());
                vocab = lessonDAO.getVocab(lesson.getId());
                sentences = lessonDAO.getSentences(lesson.getId());
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat materi pelajaran:\n" + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private class IntroPanel extends PagePanel {
        @Override
        protected void handleClick(String id) {
            if (id.equals("back")) {
                new LevelSelectPage().setVisible(true);
                dispose();
            } else if (id.equals("start")) {
                new ExercisePage().setVisible(true);
                dispose();
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = setupGraphics(g);
            AppTheme.drawNavbar(g2, VW);

            // Back
            AppTheme.drawBackButton(g2, 48, 84, 160, 36, "← Kembali ke Peta");
            registerHotspot("back", 48, 84, 160, 36);

            if (lesson == null) {
                g2.setColor(AppTheme.TEXT_MUTED);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 16));
                g2.drawString("Data pelajaran tidak ditemukan.", 48, 180);
                g2.dispose();
                return;
            }

            // Title
            g2.setColor(AppTheme.PRIMARY);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
            g2.drawString("PELAJARAN " + (lesson.getOrderIndex() + 1) + "  •  UNIT " + lesson.getUnitId(), 48, 152);

            g2.setColor(AppTheme.TEXT_DARK);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 32));
            g2.drawString(lesson.getTitle(), 48, 192);

            g2.setColor(AppTheme.TEXT_MUTED);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            g2.drawString(lesson.getDescription() != null ? lesson.getDescription() : "", 48, 216);

            // Card 1: Tujuan
            AppTheme.drawCard(g2, 48, 236, 1104, 130, 14);
            g2.setColor(AppTheme.TEXT_DARK);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 15));
            g2.drawString("Tujuan Pembelajaran", 68, 264);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            if (objectives.isEmpty()) {
                g2.setColor(AppTheme.TEXT_MUTED);
                g2.drawString("Belum ada tujuan pembelajaran.", 68, 292);
            } else {
                for (int i = 0; i < Math.min(objectives.size(), 3); i++) {
                    g2.setColor(AppTheme.PRIMARY);
                    g2.fillOval(70, 282 + i * 24, 8, 8);
                    g2.setColor(AppTheme.TEXT_DARK);
                    g2.drawString(objectives.get(i), 88, 290 + i * 24);
                }
            }

            // Card 2: Kosakata
            AppTheme.drawCard(g2, 48, 376, 1104, 220, 14);
            g2.setColor(AppTheme.TEXT_DARK);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 15));
            g2.drawString("Kosakata Baru", 68, 404);
            if (vocab.isEmpty()) {
                g2.setColor(AppTheme.TEXT_MUTED);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                g2.drawString("Belum ada kosakata untuk pelajaran ini.", 68, 434);
            } else {
                for (int i = 0; i < Math.min(vocab.size(), 8); i++) {
                    String[] pair = vocab.get(i);
                    int col = i % 2;
                    int row = i / 2;
                    int cx = 68 + col * 540;
                    int cy = 434 + row * 38;
                    g2.setColor(AppTheme.SECONDARY_DARK);
                    g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
                    g2.drawString(pair[0], cx, cy);
                    g2.setColor(AppTheme.TEXT_MUTED);
                    g2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                    g2.drawString("= " + pair[1], cx + 200, cy);
                }
            }

            // Card 3: Contoh kalimat
            AppTheme.drawCard(g2, 48, 606, 1104, 86, 14);
            g2.setColor(AppTheme.TEXT_DARK);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 15));
            g2.drawString("Contoh Kalimat", 68, 634);
            g2.setFont(new Font("Segoe UI", Font.ITALIC, 13));
            g2.setColor(AppTheme.TEXT_MUTED);
            if (sentences.isEmpty()) {
                g2.drawString("Belum ada contoh kalimat.", 68, 658);
            } else {
                for (int i = 0; i < Math.min(sentences.size(), 2); i++) {
                    g2.drawString("\"" + sentences.get(i) + "\"", 68, 656 + i * 20);
                }
            }

            // Tombol mulai
            AppTheme.drawButton(g2, 900, 700, 252, 46, "MULAI LATIHAN →",
                    AppTheme.PRIMARY, AppTheme.PRIMARY_DARK);
            registerHotspot("start", 900, 700, 252, 46);

            g2.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LessonIntroPage().setVisible(true));
    }
}
