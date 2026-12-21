package components;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ExercisePage extends JFrame {

    private final QuestionDAO questionDAO = new QuestionDAO();
    private final UserDAO userDAO = new UserDAO();
    private final ProgressDAO progressDAO = new ProgressDAO();

    private List<Question> questions = new ArrayList<>();
    private int currentIndex = 0;
    private int selectedOption = -1;
    private boolean answered = false;
    private int correctCount = 0;

    public ExercisePage() {
        setTitle(AppTheme.APP_NAME + " - Latihan");
        setSize(1200, 760);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        loadQuestions();
        setContentPane(new ExercisePanel());
    }

    private void loadQuestions() {
        if (Session.activeLesson == null) {
            return;
        }
        try {
            questions = questionDAO.findByLesson(Session.activeLesson.getId());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat soal latihan:\n" + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private class ExercisePanel extends PagePanel {
        @Override
        protected void handleClick(String id) {
            if (id.equals("back")) {
                new LevelSelectPage().setVisible(true);
                dispose();
            } else if (id.startsWith("opt_")) {
                if (!answered && !questions.isEmpty()) {
                    selectedOption = Integer.parseInt(id.substring(4));
                    repaint();
                }
            } else if (id.equals("action")) {
                handleAction();
            }
        }

        private void handleAction() {
            if (questions.isEmpty()) {
                new LevelSelectPage().setVisible(true);
                dispose();
                return;
            }
            if (!answered) {
                if (selectedOption == -1)
                    return;
                answered = true;
                Question q = questions.get(currentIndex);
                if (selectedOption == q.getCorrectOption())
                    correctCount++;
                repaint();
            } else {
                currentIndex++;
                if (currentIndex >= questions.size()) {
                    finishExercise();
                } else {
                    selectedOption = -1;
                    answered = false;
                    repaint();
                }
            }
        }

        private void finishExercise() {
            Session.lastScore = correctCount;
            Session.lastTotal = questions.size();
            int xpReward = Session.activeLesson != null ? Session.activeLesson.getXpReward() : 25;
            Session.lastXpEarned = xpReward;

            if (Session.isLoggedIn() && Session.activeLesson != null) {
                try {
                    int newXp = userDAO.addXp(Session.currentUser.getId(), xpReward);
                    Session.currentUser.setXp(newXp);
                    progressDAO.recordCompletion(
                            Session.currentUser.getId(),
                            Session.activeLesson.getId(),
                            correctCount,
                            questions.size());
                } catch (SQLException e) {
                    JOptionPane.showMessageDialog(ExercisePage.this,
                            "Gagal menyimpan progres ke database:\n" + e.getMessage(),
                            "Database Error", JOptionPane.ERROR_MESSAGE);
                }
            }

            new LessonResultPage().setVisible(true);
            dispose();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = setupGraphics(g);
            AppTheme.drawNavbar(g2, VW);

            AppTheme.drawBackButton(g2, 48, 84, 160, 36, "← Keluar Latihan");
            registerHotspot("back", 48, 84, 160, 36);

            if (questions.isEmpty()) {
                AppTheme.drawCard(g2, 48, 178, 1104, 220, 14);
                g2.setColor(AppTheme.TEXT_DARK);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 20));
                g2.drawString("Belum ada soal untuk pelajaran ini.", 78, 250);
                g2.setColor(AppTheme.TEXT_MUTED);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                g2.drawString("Silakan tambahkan soal melalui Panel Admin atau kembali ke peta belajar.", 78, 286);
                AppTheme.drawButton(g2, 48, 430, 220, 46, "KEMBALI KE PETA",
                        AppTheme.PRIMARY, AppTheme.PRIMARY_DARK);
                registerHotspot("action", 48, 430, 220, 46);
                g2.dispose();
                return;
            }

            Question q = questions.get(currentIndex);

            // Progress
            g2.setColor(AppTheme.TEXT_MUTED);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
            g2.drawString("Soal " + (currentIndex + 1) + " dari " + questions.size(), 48, 142);
            AppTheme.drawProgressBar(g2, 48, 152, 1104, 12,
                    (float) currentIndex / questions.size(), AppTheme.PRIMARY);

            // Question card
            AppTheme.drawCard(g2, 48, 178, 1104, 120, 14);
            g2.setColor(AppTheme.TEXT_MUTED);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
            g2.drawString("PILIH JAWABAN YANG TEPAT", 68, 202);
            g2.setColor(AppTheme.TEXT_DARK);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 20));
            g2.drawString(q.getQuestionText(), 68, 248);

            // Options
            int correct = q.getCorrectOption();
            for (int i = 0; i < 4; i++) {
                int ox = 48, oy = 314 + i * 70, ow = 1104, oh = 60;
                Color border = AppTheme.BORDER_LIGHT;
                Color fill = Color.WHITE;
                if (answered) {
                    if (i == correct) {
                        fill = AppTheme.SUCCESS_SOFT;
                        border = AppTheme.SUCCESS;
                    } else if (i == selectedOption && selectedOption != correct) {
                        fill = AppTheme.RED_SOFT;
                        border = AppTheme.RED_ERROR;
                    }
                } else if (i == selectedOption) {
                    fill = AppTheme.PRIMARY_SOFT;
                    border = AppTheme.PRIMARY;
                }
                g2.setColor(new Color(15, 23, 42, 12));
                g2.fillRoundRect(ox, oy + 3, ow, oh, 12, 12);
                g2.setColor(fill);
                g2.fillRoundRect(ox, oy, ow, oh, 12, 12);
                g2.setColor(border);
                g2.setStroke(new BasicStroke(1.6f));
                g2.drawRoundRect(ox, oy, ow - 1, oh - 1, 12, 12);
                g2.setColor(AppTheme.TEXT_DARK);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 15));
                g2.drawString((i + 1) + ".  " + q.getOption(i), ox + 24, oy + 36);
                if (!answered)
                    registerHotspot("opt_" + i, ox, oy, ow, oh);
            }

            // Bottom banner
            Color bannerBg = AppTheme.INPUT_BG;
            String feedback = "Pilih salah satu jawaban di atas";
            Color feedbackCol = AppTheme.TEXT_MUTED;
            Color btnMain = AppTheme.PRIMARY, btnDark = AppTheme.PRIMARY_DARK;
            String btnText = "PERIKSA";
            if (answered) {
                if (selectedOption == correct) {
                    bannerBg = AppTheme.SUCCESS_SOFT;
                    feedback = "Luar biasa! Jawabanmu tepat.";
                    feedbackCol = AppTheme.SUCCESS_DARK;
                    btnMain = AppTheme.SUCCESS;
                    btnDark = AppTheme.SUCCESS_DARK;
                } else {
                    bannerBg = AppTheme.RED_SOFT;
                    feedback = "Kurang tepat! Jawaban benar: " + (correct + 1) + ". " + q.getOption(correct);
                    feedbackCol = AppTheme.RED_ERROR;
                    btnMain = AppTheme.RED_ERROR;
                    btnDark = AppTheme.RED_DARK;
                }
                btnText = "LANJUT";
            }

            g2.setColor(bannerBg);
            g2.fillRoundRect(48, 636, 1104, 90, 14, 14);
            g2.setColor(AppTheme.BORDER_LIGHT);
            g2.setStroke(new BasicStroke(1.3f));
            g2.drawRoundRect(48, 636, 1104, 90, 14, 14);
            g2.setColor(feedbackCol);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 15));
            g2.drawString(feedback, 74, 690);

            AppTheme.drawButton(g2, 1000, 660, 152, 46, btnText, btnMain, btnDark);
            registerHotspot("action", 1000, 660, 152, 46);

            g2.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ExercisePage().setVisible(true));
    }
}
