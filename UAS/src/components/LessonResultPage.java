package components;

import javax.swing.*;
import java.awt.*;

public class LessonResultPage extends JFrame {

    public LessonResultPage() {
        setTitle(AppTheme.APP_NAME + " - Hasil Belajar");
        setSize(1200, 760);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setContentPane(new ResultPanel());
    }

    private class ResultPanel extends PagePanel {
        @Override
        protected void handleClick(String id) {
            if (id.equals("again")) {
                new ExercisePage().setVisible(true);
                dispose();
            } else if (id.equals("map")) {
                new LevelSelectPage().setVisible(true);
                dispose();
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = setupGraphics(g);
            AppTheme.drawNavbar(g2, VW);

            int cx = 600;

            // Lingkaran sukses dengan centang
            g2.setColor(AppTheme.SUCCESS_SOFT);
            g2.fillOval(cx - 80, 110, 160, 160);
            g2.setColor(AppTheme.SUCCESS);
            g2.setStroke(new BasicStroke(7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(cx - 30, 190, cx - 8, 214);
            g2.drawLine(cx - 8, 214, cx + 36, 160);

            // Judul
            g2.setColor(AppTheme.TEXT_DARK);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 34));
            FontMetrics fm = g2.getFontMetrics();
            String t = "Hebat! Pelajaran Selesai";
            g2.drawString(t, cx - fm.stringWidth(t) / 2, 320);

            g2.setColor(AppTheme.TEXT_MUTED);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 15));
            String lessonTitle = Session.activeLesson != null ? Session.activeLesson.getTitle() : "Pelajaran";
            int unitId = Session.activeLesson != null ? Session.activeLesson.getUnitId() : 1;
            String sub = lessonTitle + " • Unit " + unitId;
            FontMetrics fs = g2.getFontMetrics();
            g2.drawString(sub, cx - fs.stringWidth(sub) / 2, 348);

            // Stats
            int sx = 250, sy = 380, sw = 700, sh = 130;
            AppTheme.drawCard(g2, sx, sy, sw, sh, 16);
            int total = Session.lastTotal, score = Session.lastScore;
            int acc = total > 0 ? (score * 100 / total) : 0;
            int xpEarned = Session.lastXpEarned > 0 ? Session.lastXpEarned : 25;

            drawStat(g2, sx + sw / 4, sy + 30, "Skor", score + " / " + total, AppTheme.PRIMARY);
            drawStat(g2, sx + sw / 2, sy + 30, "Akurasi", acc + "%", AppTheme.SECONDARY_DARK);
            drawStat(g2, sx + sw * 3 / 4, sy + 30, "XP", "+" + xpEarned, AppTheme.ORANGE);

            // Buttons
            AppTheme.drawGhostButton(g2, 430, 560, 160, 48, "ULANGI");
            registerHotspot("again", 430, 560, 160, 48);

            AppTheme.drawButton(g2, 610, 560, 220, 48, "KEMBALI KE PETA",
                    AppTheme.PRIMARY, AppTheme.PRIMARY_DARK);
            registerHotspot("map", 610, 560, 220, 48);

            // Total XP info
            int totalXp = Session.isLoggedIn() ? Session.currentUser.getXp() : 0;
            g2.setColor(AppTheme.TEXT_MUTED);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            String xpInfo = "Total XP kamu sekarang: " + totalXp + " XP";
            FontMetrics fx = g2.getFontMetrics();
            g2.drawString(xpInfo, cx - fx.stringWidth(xpInfo) / 2, 650);

            g2.dispose();
        }

        private void drawStat(Graphics2D g2, int cx, int cy, String label, String value, Color color) {
            g2.setColor(AppTheme.TEXT_MUTED);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
            FontMetrics fl = g2.getFontMetrics();
            g2.drawString(label, cx - fl.stringWidth(label) / 2, cy);

            g2.setColor(color);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 28));
            FontMetrics fv = g2.getFontMetrics();
            g2.drawString(value, cx - fv.stringWidth(value) / 2, cy + 44);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LessonResultPage().setVisible(true));
    }
}
