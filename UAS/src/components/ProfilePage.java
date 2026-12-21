package components;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProfilePage extends JFrame {

    private final ProgressDAO progressDAO = new ProgressDAO();
    private final LessonDAO lessonDAO = new LessonDAO();

    private int completedCount = 0;
    private int totalLessons = 0;
    private List<UserProgress> recentHistory = new ArrayList<>();

    public ProfilePage() {
        setTitle(AppTheme.APP_NAME + " - Profil Pelajar");
        setSize(1200, 760);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        loadData();
        setContentPane(new ProfilePanel());
    }

    private void loadData() {
        try {
            totalLessons = lessonDAO.findAll().size();
            if (Session.isLoggedIn()) {
                int userId = Session.currentUser.getId();
                completedCount = progressDAO.completedCount(userId);
                recentHistory = progressDAO.findRecentByUser(userId, 3);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat data profil:\n" + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private class ProfilePanel extends PagePanel {
        @Override
        protected void handleClick(String id) {
            if (id.equals("back")) {
                new LevelSelectPage().setVisible(true);
                dispose();
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = setupGraphics(g);
            AppTheme.drawNavbar(g2, VW);

            AppTheme.drawBackButton(g2, 48, 84, 160, 36, "← Kembali ke Peta");
            registerHotspot("back", 48, 84, 160, 36);

            String name = Session.isLoggedIn() ? Session.currentUser.getName() : "Guest";
            String email = Session.isLoggedIn() ? Session.currentUser.getEmail() : "-";
            String initial = Session.isLoggedIn() ? Session.currentUser.getInitial() : "G";
            String role = Session.isLoggedIn() ? Session.currentUser.getRole().toUpperCase() : "USER";
            int xp = Session.isLoggedIn() ? Session.currentUser.getXp() : 0;

            // Header kartu profil
            AppTheme.drawCard(g2, 48, 140, 1104, 180, 16);
            AppTheme.drawAvatar(g2, 88, 172, 116, initial);
            g2.setColor(AppTheme.TEXT_DARK);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 28));
            g2.drawString(name, 234, 214);
            g2.setColor(AppTheme.TEXT_MUTED);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            g2.drawString(email + "  •  Role: " + role, 234, 240);
            g2.setColor(AppTheme.PRIMARY);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
            g2.drawString(xp >= 100 ? "LIGA PERAK" : "LIGA PERUNGGU", 234, 268);

            // Stats cards
            drawStatCard(g2, 48, 340, 356, 130, "Total XP", xp + " XP", AppTheme.PRIMARY);
            drawStatCard(g2, 422, 340, 356, 130, "Pelajaran Selesai",
                    completedCount + " / " + totalLessons, AppTheme.SECONDARY_DARK);
            String lastAcc = Session.lastTotal > 0 ? (Session.lastScore * 100 / Session.lastTotal) + "%"
                    : (!recentHistory.isEmpty() ? recentHistory.get(0).getAccuracyPercent() + "%" : "-");
            drawStatCard(g2, 796, 340, 356, 130, "Akurasi Terakhir", lastAcc, AppTheme.ORANGE);

            // Riwayat belajar
            AppTheme.drawCard(g2, 48, 492, 1104, 236, 16);
            g2.setColor(AppTheme.TEXT_DARK);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
            g2.drawString("Riwayat Belajar Terakhir", 68, 526);

            if (recentHistory.isEmpty()) {
                g2.setColor(AppTheme.TEXT_MUTED);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                g2.drawString("Belum ada riwayat pelajaran selesai. Mulai belajar untuk mencatat progresmu!", 68, 580);
            } else {
                for (int i = 0; i < recentHistory.size(); i++) {
                    UserProgress p = recentHistory.get(i);
                    int y = 554 + i * 54;
                    if (i > 0) {
                        g2.setColor(AppTheme.BORDER_LIGHT);
                        g2.drawLine(68, y - 12, 1132, y - 12);
                    }
                    g2.setColor(AppTheme.TEXT_DARK);
                    g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
                    g2.drawString(p.getLessonTitle(), 68, y + 14);

                    g2.setColor(AppTheme.SUCCESS_DARK);
                    g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                    g2.drawString("✓ Selesai (" + p.getScore() + "/" + p.getTotal() + ")", 700, y + 14);

                    g2.setColor(AppTheme.SECONDARY_DARK);
                    g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                    g2.drawString(p.getAccuracyPercent() + "%", 1050, y + 14);
                }
            }

            g2.dispose();
        }

        private void drawStatCard(Graphics2D g2, int x, int y, int w, int h,
                String label, String value, Color color) {
            AppTheme.drawCard(g2, x, y, w, h, 16);
            g2.setColor(AppTheme.TEXT_MUTED);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
            g2.drawString(label, x + 20, y + 32);
            g2.setColor(color);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 34));
            g2.drawString(value, x + 20, y + 82);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ProfilePage().setVisible(true));
    }
}
