package components;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class GuidebookPage extends JFrame {

    private final LessonDAO lessonDAO = new LessonDAO();
    private final ProgressDAO progressDAO = new ProgressDAO();

    private List<Lesson> lessons = new ArrayList<>();
    private Set<Integer> completedIds = new HashSet<>();
    private LessonDAO.UnitInfo unitInfo;

    public GuidebookPage() {
        setTitle(AppTheme.APP_NAME + " - Buku Panduan Unit 1");
        setSize(1200, 760);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        loadData();
        setContentPane(new GuidePanel());
    }

    private void loadData() {
        try {
            lessons = lessonDAO.findAll();
            if (!lessons.isEmpty()) {
                unitInfo = lessonDAO.getUnitInfo(lessons.get(0).getUnitId());
            }
            if (Session.isLoggedIn()) {
                completedIds = progressDAO.getCompletedLessonIds(Session.currentUser.getId());
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat buku panduan:\n" + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private int findNextLessonIndex() {
        for (int i = 0; i < lessons.size(); i++) {
            if (!completedIds.contains(lessons.get(i).getId())) {
                return i;
            }
        }
        return -1;
    }

    private class GuidePanel extends PagePanel {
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

            // Header
            g2.setColor(AppTheme.PRIMARY);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
            g2.drawString("BUKU PANDUAN  •  UNIT 1", 48, 152);

            g2.setColor(AppTheme.TEXT_DARK);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 32));
            g2.drawString(unitInfo != null ? unitInfo.title() : "Greetings, Perkenalan & Percakapan Dasar", 48, 192);

            g2.setColor(AppTheme.TEXT_MUTED);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            g2.drawString(unitInfo != null ? unitInfo.description()
                    : "Unit ini berisi pelajaran dasar untuk berbicara sehari-hari.", 48, 218);

            // List pelajaran
            AppTheme.drawCard(g2, 48, 240, 720, 480, 16);
            g2.setColor(AppTheme.TEXT_DARK);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
            g2.drawString("Daftar Pelajaran", 68, 272);

            int nextIdx = findNextLessonIndex();
            int maxVisible = Math.min(lessons.size(), 6);
            for (int i = 0; i < maxVisible; i++) {
                Lesson l = lessons.get(i);
                int y = 302 + i * 68;
                boolean done = completedIds.contains(l.getId());
                boolean active = !done && i == nextIdx;

                Color cMain = done ? AppTheme.GOLD : (active ? AppTheme.PRIMARY : AppTheme.LOCKED_GRAY);
                Color cShadow = done ? AppTheme.ORANGE_DARK : (active ? AppTheme.PRIMARY_DARK : AppTheme.LOCKED_DARK);
                g2.setColor(cShadow);
                g2.fillOval(66, y + 3, 42, 42);
                g2.setColor(cMain);
                g2.fillOval(66, y, 42, 42);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 18));
                FontMetrics fn = g2.getFontMetrics();
                String num = String.valueOf(i + 1);
                g2.drawString(num, 87 - fn.stringWidth(num) / 2, y + 28);

                g2.setColor(AppTheme.TEXT_DARK);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 15));
                g2.drawString(l.getTitle(), 122, y + 20);

                String status = done ? "✓ Selesai" : (active ? "Sedang dipelajari" : "Terkunci");
                g2.setColor(done ? AppTheme.SUCCESS_DARK : (active ? AppTheme.SECONDARY_DARK : AppTheme.TEXT_MUTED));
                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                g2.drawString(status, 122, y + 40);

                if (i < maxVisible - 1) {
                    g2.setColor(AppTheme.BORDER_LIGHT);
                    g2.drawLine(66, y + 60, 748, y + 60);
                }
            }

            // Tips
            AppTheme.drawCard(g2, 788, 240, 364, 480, 16);
            g2.setColor(AppTheme.ORANGE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
            g2.drawString("TIPS BELAJAR", 808, 272);

            g2.setColor(AppTheme.TEXT_DARK);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 18));
            g2.drawString("5 Kebiasaan Belajar Efektif", 808, 302);

            String[] tips = {
                    "1. Pelajari 3–5 kosakata per hari",
                    "2. Ulangi pelajaran lama sebelum",
                    "    memulai yang baru",
                    "3. Latih pengucapan dengan suara lantang",
                    "4. Tulis contoh kalimatmu sendiri",
                    "5. Jangan takut salah saat berlatih",
                    "",
                    "Tips tambahan:",
                    "• Gunakan menu 'Speak & Listen'",
                    "  untuk melatih pendengaran.",
                    "• Catat kesalahanmu di 'Mistake Book'",
                    "  agar tidak terulang."
            };
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            int ty = 336;
            for (String t : tips) {
                g2.setColor(t.startsWith("Tips tambahan") ? AppTheme.ORANGE : AppTheme.TEXT_DARK);
                g2.drawString(t, 808, ty);
                ty += 26;
            }

            g2.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GuidebookPage().setVisible(true));
    }
}
