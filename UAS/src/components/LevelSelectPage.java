package components;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class LevelSelectPage extends JFrame {

    private final LessonDAO lessonDAO = new LessonDAO();
    private final ProgressDAO progressDAO = new ProgressDAO();

    private List<Lesson> lessons = new ArrayList<>();
    private Set<Integer> completedIds = new HashSet<>();
    private int completedCount = 0;
    private LessonDAO.UnitInfo unitInfo;

    public LevelSelectPage() {
        setTitle(AppTheme.APP_NAME + " - Peta Belajar Bahasa Inggris");
        setSize(1200, 760);
        setMinimumSize(new Dimension(1000, 650));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        loadData();
        setContentPane(new MapPanel());
    }

    private void loadData() {
        try {
            lessons = lessonDAO.findAll();
            if (!lessons.isEmpty()) {
                unitInfo = lessonDAO.getUnitInfo(lessons.get(0).getUnitId());
            }
            if (Session.isLoggedIn()) {
                int userId = Session.currentUser.getId();
                completedCount = progressDAO.completedCount(userId);
                completedIds = progressDAO.getCompletedLessonIds(userId);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat data peta belajar:\n" + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private int findNextLessonIndex() {
        for (int i = 0; i < lessons.size(); i++) {
            if (!completedIds.contains(lessons.get(i).getId())) {
                return i;
            }
        }
        return lessons.isEmpty() ? -1 : lessons.size() - 1;
    }

    private class MapPanel extends PagePanel {

        private final Point[] basePoints = {
                new Point(260, 610), new Point(450, 580), new Point(630, 610),
                new Point(660, 460), new Point(460, 410), new Point(250, 340)
        };

        private Point[] getNodePoints() {
            int n = lessons.size();
            if (n <= basePoints.length) {
                Point[] pts = new Point[n];
                System.arraycopy(basePoints, 0, pts, 0, n);
                return pts;
            }
            Point[] pts = new Point[n];
            System.arraycopy(basePoints, 0, pts, 0, basePoints.length);
            for (int i = basePoints.length; i < n; i++) {
                int extra = i - basePoints.length;
                int x = 250 + ((extra % 3) * 190);
                int y = Math.max(240, 270 - (extra / 3) * 70);
                pts[i] = new Point(x, y);
            }
            return pts;
        }

        private int getNodeStatus(int idx, int nextIdx) {
            Lesson l = lessons.get(idx);
            if (completedIds.contains(l.getId())) {
                return 0; // selesai
            }
            if (idx == nextIdx || idx == 0) {
                return 1; // aktif
            }
            return 2; // terkunci
        }

        @Override
        protected void handleClick(String id) {
            if (id.startsWith("node_")) {
                int idx = Integer.parseInt(id.substring(5));
                if (idx >= 0 && idx < lessons.size()) {
                    Session.activeLesson = lessons.get(idx);
                    new LessonIntroPage().setVisible(true);
                    dispose();
                }
            } else if (id.equals("start_learn")) {
                int nextIdx = findNextLessonIndex();
                if (nextIdx < 0) {
                    JOptionPane.showMessageDialog(LevelSelectPage.this,
                            "Belum ada pelajaran di database.", "Info", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }
                Session.activeLesson = lessons.get(nextIdx);
                new LessonIntroPage().setVisible(true);
                dispose();
            } else if (id.equals("guidebook")) {
                new GuidebookPage().setVisible(true);
                dispose();
            } else if (id.startsWith("tool_")) {
                Session.activeToolTab = Integer.parseInt(id.substring(5));
                new StudyToolsPage().setVisible(true);
                dispose();
            } else if (id.equals("profile")) {
                new ProfilePage().setVisible(true);
                dispose();
            } else if (id.equals("admin")) {
                new AdminPage().setVisible(true);
                dispose();
            } else if (id.equals("exit")) {
                Session.logout();
                new GameWelcomePage().setVisible(true);
                dispose();
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = setupGraphics(g);
            AppTheme.drawNavbar(g2, VW);
            drawTopRight(g2);
            drawMainCard(g2);
            drawSidebar(g2);
            g2.dispose();
        }

        private void drawTopRight(Graphics2D g2) {
            AppTheme.drawPill(g2, 260, 18, 118, 32, "Pemula (A1)", true);
            AppTheme.drawPill(g2, 388, 18, 118, 32, "Menengah (B1)", false);
            AppTheme.drawPill(g2, 516, 18, 118, 32, "Mahir (C1)", false);

            if (Session.isLoggedIn() && Session.currentUser.isAdmin()) {
                AppTheme.drawGhostButton(g2, 822, 18, 92, 32, "Admin");
                registerHotspot("admin", 822, 18, 92, 32);
            }

            String name = Session.isLoggedIn() ? Session.currentUser.getName() : "Guest";
            String initial = Session.isLoggedIn() ? Session.currentUser.getInitial() : "G";
            int xp = Session.isLoggedIn() ? Session.currentUser.getXp() : 0;
            String shortName = name.length() > 11 ? name.substring(0, 10) + "…" : name;

            AppTheme.drawAvatar(g2, 928, 14, 40, initial);
            g2.setColor(AppTheme.TEXT_DARK);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
            g2.drawString(shortName, 976, 34);
            g2.setColor(AppTheme.TEXT_MUTED);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            g2.drawString("Total " + xp + " XP", 976, 50);
            registerHotspot("profile", 928, 14, 174, 44);

            AppTheme.drawGhostButton(g2, 1110, 18, 66, 32, "Keluar");
            registerHotspot("exit", 1110, 18, 66, 32);
        }

        private void drawMainCard(Graphics2D g2) {
            AppTheme.drawCard(g2, 28, 90, 836, 645, 18);

            int bx = 48, by = 106, bw = 796, bh = 84;
            g2.setColor(AppTheme.PRIMARY_DARK);
            g2.fillRoundRect(bx, by + 4, bw, bh, 16, 16);
            GradientPaint bannerGp = new GradientPaint(bx, by, AppTheme.GRADIENT_START, bx + bw, by + bh,
                    AppTheme.GRADIENT_END);
            g2.setPaint(bannerGp);
            g2.fillRoundRect(bx, by, bw, bh, 16, 16);
            g2.setColor(AppTheme.PRIMARY_SOFT);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            g2.drawString("UNIT 1  •  " + (unitInfo != null ? unitInfo.level().toUpperCase() : "PONDASI BAHASA INGGRIS"),
                    bx + 18, by + 28);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 19));
            g2.drawString(unitInfo != null ? unitInfo.title() : "Greetings, Perkenalan & Percakapan Dasar",
                    bx + 18, by + 58);

            int gx = 700, gy = by + 20, gw = 126, gh = 42;
            g2.setColor(new Color(30, 27, 75, 55));
            g2.fillRoundRect(gx, gy + 3, gw, gh, 12, 12);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(gx, gy, gw, gh, 12, 12);
            g2.setColor(AppTheme.PRIMARY_DARK);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString("BUKU PANDUAN", gx + (gw - fm.stringWidth("BUKU PANDUAN")) / 2,
                    gy + (gh - fm.getHeight()) / 2 + fm.getAscent());
            registerHotspot("guidebook", gx, gy, gw, gh);

            Point[] pts = getNodePoints();
            if (pts.length > 0) {
                drawStonePath(g2, pts);
                int nextIdx = findNextLessonIndex();
                for (int i = 0; i < pts.length; i++) {
                    int status = getNodeStatus(i, nextIdx);
                    drawLessonNode(g2, pts[i].x, pts[i].y,
                            (i + 1) + ". " + lessons.get(i).getTitle(), status, i);
                }
                int btnXp = nextIdx >= 0 ? lessons.get(nextIdx).getXpReward() : 25;
                AppTheme.drawButton(g2, 268, 678, 360, 46, "MULAI BELAJAR  (+" + btnXp + " XP)",
                        AppTheme.PRIMARY, AppTheme.PRIMARY_DARK);
                registerHotspot("start_learn", 268, 678, 360, 46);
            } else {
                g2.setColor(AppTheme.TEXT_MUTED);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 16));
                g2.drawString("Belum ada pelajaran. Tambahkan melalui Panel Admin.", 240, 420);
            }
        }

        private void drawStonePath(Graphics2D g2, Point[] pts) {
            Path2D center = new Path2D.Float();
            center.moveTo(pts[0].x, 660);
            for (int i = 0; i < pts.length; i++) {
                Point cur = pts[i];
                if (i == 0)
                    center.lineTo(cur.x, cur.y);
                else {
                    Point prev = pts[i - 1];
                    center.quadTo(prev.x, prev.y, (prev.x + cur.x) / 2.0, (prev.y + cur.y) / 2.0);
                    if (i == pts.length - 1)
                        center.quadTo(cur.x, cur.y, cur.x, cur.y);
                }
            }
            int steps = 54;
            List<Point2D.Double> sampled = samplePath(center, steps);
            Color stoneLight = new Color(238, 242, 255);
            Color stoneMid = new Color(224, 231, 255);
            Color stoneShadow = new Color(199, 210, 254);
            for (int i = sampled.size() - 1; i >= 0; i--) {
                Point2D.Double cur = sampled.get(i);
                Point2D.Double prev = sampled.get(Math.max(0, i - 1));
                Point2D.Double next = sampled.get(Math.min(sampled.size() - 1, i + 1));
                double angle = Math.atan2(next.y - prev.y, next.x - prev.x);
                Graphics2D gg = (Graphics2D) g2.create();
                gg.translate(cur.x, cur.y);
                gg.rotate(angle);
                int w = 86, h = 38;
                gg.setColor(stoneShadow);
                gg.fillRoundRect(-w / 2, -h / 2 + 3, w, h, 14, 14);
                gg.setColor(stoneLight);
                gg.fillRoundRect(-w / 2, -h / 2, w, h - 2, 14, 14);
                if (i % 2 == 0) {
                    gg.setColor(stoneMid);
                    gg.fillRoundRect(-w / 2 + 4, -h / 2 + 3, w - 8, h - 8, 12, 12);
                } else {
                    gg.setColor(AppTheme.BG_CANVAS);
                    gg.fillRoundRect(-w / 2 + 8, -h / 2 + 4, w - 16, h - 11, 10, 10);
                }
                gg.dispose();
            }
        }

        private List<Point2D.Double> samplePath(Path2D path, int steps) {
            List<Point2D.Double> raw = new ArrayList<>();
            PathIterator pi = path.getPathIterator(null, 1.0);
            double[] coords = new double[6];
            while (!pi.isDone()) {
                int t = pi.currentSegment(coords);
                if (t == PathIterator.SEG_MOVETO || t == PathIterator.SEG_LINETO)
                    raw.add(new Point2D.Double(coords[0], coords[1]));
                pi.next();
            }
            List<Point2D.Double> sampled = new ArrayList<>();
            if (raw.size() < 2)
                return raw;
            double[] cum = new double[raw.size()];
            for (int i = 1; i < raw.size(); i++)
                cum[i] = cum[i - 1] + raw.get(i - 1).distance(raw.get(i));
            double total = cum[raw.size() - 1];
            int seg = 0;
            for (int i = 0; i <= steps; i++) {
                double target = total * i / steps;
                while (seg < raw.size() - 2 && cum[seg + 1] < target)
                    seg++;
                Point2D.Double p1 = raw.get(seg), p2 = raw.get(seg + 1);
                double segLen = cum[seg + 1] - cum[seg];
                double frac = segLen > 0 ? (target - cum[seg]) / segLen : 0;
                sampled.add(new Point2D.Double(p1.x + (p2.x - p1.x) * frac, p1.y + (p2.y - p1.y) * frac));
            }
            return sampled;
        }

        private void drawLessonNode(Graphics2D g2, int cx, int cy, String label, int status, int idx) {
            int r = 30;
            Color main, shadow;
            if (status == 0) {
                main = AppTheme.GOLD;
                shadow = AppTheme.ORANGE_DARK;
            } else if (status == 1) {
                main = AppTheme.PRIMARY;
                shadow = AppTheme.PRIMARY_DARK;
            } else {
                main = AppTheme.LOCKED_GRAY;
                shadow = AppTheme.LOCKED_DARK;
            }

            if (status == 1) {
                g2.setColor(new Color(79, 70, 229, 55));
                g2.fillOval(cx - r - 9, cy - r - 9, (r + 9) * 2, (r + 9) * 2);
            }
            g2.setColor(shadow);
            g2.fillOval(cx - r, cy - r + 5, r * 2, r * 2);
            g2.setColor(main);
            g2.fillOval(cx - r, cy - r, r * 2, r * 2);
            if (status != 2) {
                g2.setColor(new Color(255, 255, 255, 65));
                g2.fillOval(cx - r + 6, cy - r + 6, r * 2 - 12, r * 2 - 12);
            }
            if (status == 0) {
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(cx - 10, cy, cx - 3, cy + 8);
                g2.drawLine(cx - 3, cy + 8, cx + 11, cy - 8);
            } else if (status == 1) {
                Polygon st = new Polygon();
                for (int i = 0; i < 10; i++) {
                    double a = Math.PI * i / 5.0 - Math.PI / 2;
                    int rad = (i % 2 == 0) ? 14 : 6;
                    st.addPoint(cx + (int) (Math.cos(a) * rad), cy + (int) (Math.sin(a) * rad));
                }
                g2.setColor(Color.WHITE);
                g2.fillPolygon(st);
            } else {
                g2.setColor(AppTheme.TEXT_MUTED);
                g2.fillRoundRect(cx - 9, cy - 2, 18, 14, 4, 4);
                g2.setStroke(new BasicStroke(3f));
                g2.drawArc(cx - 6, cy - 13, 12, 15, 0, 180);
                g2.setColor(AppTheme.LOCKED_DARK);
                g2.fillOval(cx - 2, cy + 3, 4, 5);
            }
            g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
            g2.setColor(status == 2 ? AppTheme.TEXT_MUTED : AppTheme.TEXT_DARK);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(label, cx - fm.stringWidth(label) / 2, cy + r + 18);

            if (status != 2)
                registerHotspot("node_" + idx, cx - r, cy - r, r * 2, r * 2);
        }

        private void drawSidebar(Graphics2D g2) {
            int total = lessons.size();
            float frac = total > 0 ? (completedCount / (float) total) : 0f;

            // Progres
            AppTheme.drawCard(g2, 884, 90, 288, 104, 16);
            g2.setColor(AppTheme.TEXT_DARK);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
            g2.drawString("Progres Belajar", 902, 120);
            g2.setColor(AppTheme.TEXT_MUTED);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
            g2.drawString(completedCount + " dari " + total + " pelajaran selesai", 902, 144);
            AppTheme.drawProgressBar(g2, 902, 156, 252, 12, frac, AppTheme.PRIMARY);
            g2.setColor(AppTheme.TEXT_MUTED);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            g2.drawString("Lanjutkan Unit 1 untuk membuka pelajaran berikutnya", 902, 186);

            // Target Harian
            int dailyDone = Math.min(3, completedCount);
            AppTheme.drawCard(g2, 884, 208, 288, 112, 16);
            g2.setColor(AppTheme.TEXT_DARK);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
            g2.drawString("Target Harian", 902, 238);
            g2.setColor(AppTheme.TEXT_MUTED);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
            g2.drawString("Selesaikan 3 pelajaran hari ini", 902, 262);
            AppTheme.drawProgressBar(g2, 902, 274, 252, 12, dailyDone / 3f, AppTheme.ORANGE);
            g2.setColor(AppTheme.TEXT_MUTED);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            g2.drawString(dailyDone + " / 3 pelajaran selesai", 902, 306);

            // Kosakata
            AppTheme.drawCard(g2, 884, 334, 288, 168, 16);
            g2.setColor(AppTheme.SECONDARY_DARK);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            g2.drawString("KOSAKATA HARI INI", 902, 360);
            g2.setColor(AppTheme.TEXT_DARK);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 22));
            g2.drawString("Accomplish", 902, 390);
            g2.setColor(AppTheme.TEXT_MUTED);
            g2.setFont(new Font("Segoe UI", Font.ITALIC, 12));
            g2.drawString("/əˈkɑːmplɪʃ/  •  Kata Kerja", 902, 410);
            g2.setColor(AppTheme.TEXT_DARK);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            g2.drawString("Arti: Menyelesaikan / Mencapai", 902, 438);
            g2.setColor(AppTheme.TEXT_MUTED);
            g2.setFont(new Font("Segoe UI", Font.ITALIC, 12));
            g2.drawString("\"You can accomplish anything\"", 902, 458);
            g2.drawString("\"with practice.\"", 902, 476);

            // Alat Belajar
            AppTheme.drawCard(g2, 884, 516, 288, 206, 16);
            g2.setColor(AppTheme.TEXT_DARK);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
            g2.drawString("Alat Belajar", 902, 546);
            drawToolBadge(g2, 902, 562, "Tips", "Grammar", "A+", "tool_0");
            drawToolBadge(g2, 1034, 562, "Mistake", "Book", "✎", "tool_1");
            drawToolBadge(g2, 902, 638, "Word", "Bank", "1+2", "tool_2");
            drawToolBadge(g2, 1034, 638, "Speak &", "Listen", "♪", "tool_3");
        }

        private void drawToolBadge(Graphics2D g2, int x, int y, String l1, String l2, String sym, String id) {
            int w = 112, h = 64;
            g2.setColor(AppTheme.SECONDARY_DARK);
            g2.fillRoundRect(x, y + 3, w, h, 14, 14);
            g2.setColor(AppTheme.SECONDARY);
            g2.fillRoundRect(x, y, w, h, 14, 14);
            g2.setColor(new Color(255, 255, 255, 235));
            g2.fillOval(x + w / 2 - 16, y + 4, 32, 26);
            g2.setColor(AppTheme.SECONDARY_DARK);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
            FontMetrics fmS = g2.getFontMetrics();
            g2.drawString(sym, x + w / 2 - fmS.stringWidth(sym) / 2, y + 22);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(l1, x + (w - fm.stringWidth(l1)) / 2, y + 45);
            g2.drawString(l2, x + (w - fm.stringWidth(l2)) / 2, y + 57);
            registerHotspot(id, x, y, w, h);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LevelSelectPage().setVisible(true));
    }
}
