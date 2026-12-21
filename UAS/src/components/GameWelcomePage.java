package components;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;

public class GameWelcomePage extends JFrame {

    private static final int VIRTUAL_W = 960;
    private static final int VIRTUAL_H = 540;
    private static final int START_X = 355;
    private static final int START_Y = 278;
    private static final int START_W = 250;
    private static final int START_H = 66;

    private final GameCanvas canvas;

    public GameWelcomePage() {
        setTitle(AppTheme.APP_NAME + " - Belajar Bahasa Inggris");
        setSize(960, 560);
        setMinimumSize(new Dimension(800, 480));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        canvas = new GameCanvas();
        setContentPane(canvas);

        canvas.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (getStartButtonBounds().contains(e.getPoint())) {
                    if (!Session.isLoggedIn()) {
                        new LoginPage().setVisible(true);
                    } else if (Session.currentUser.isAdmin()) {
                        new AdminPage().setVisible(true);
                    } else {
                        new LevelSelectPage().setVisible(true);
                    }
                    dispose();
                }
            }
        });
        canvas.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                boolean onStart = getStartButtonBounds().contains(e.getPoint());
                canvas.setStartHovered(onStart);
                canvas.setCursor(onStart ? new Cursor(Cursor.HAND_CURSOR) : new Cursor(Cursor.DEFAULT_CURSOR));
            }
        });
    }

    private Rectangle getStartButtonBounds() {
        double scale = Math.min(canvas.getWidth() / (double) VIRTUAL_W, canvas.getHeight() / (double) VIRTUAL_H);
        int drawW = (int) (VIRTUAL_W * scale);
        int drawH = (int) (VIRTUAL_H * scale);
        int ox = (canvas.getWidth() - drawW) / 2;
        int oy = (canvas.getHeight() - drawH) / 2;
        return new Rectangle(ox + (int) (START_X * scale), oy + (int) (START_Y * scale),
                (int) (START_W * scale), (int) (START_H * scale));
    }

    private class GameCanvas extends JPanel {
        private boolean startHovered = false;

        public GameCanvas() {
            setBackground(AppTheme.BG_CANVAS);
        }

        public void setStartHovered(boolean hovered) {
            if (this.startHovered != hovered) {
                this.startHovered = hovered;
                repaint();
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            double scale = Math.min(getWidth() / (double) VIRTUAL_W, getHeight() / (double) VIRTUAL_H);
            int drawW = (int) (VIRTUAL_W * scale), drawH = (int) (VIRTUAL_H * scale);
            g2.translate((getWidth() - drawW) / 2, (getHeight() - drawH) / 2);
            g2.scale(scale, scale);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            // Latar gradasi selaras palet Englify (Slate -> Indigo/Sky lembut)
            GradientPaint gp = new GradientPaint(0, 0, AppTheme.BG_CANVAS, VIRTUAL_W, VIRTUAL_H, AppTheme.PRIMARY_SOFT);
            g2.setPaint(gp);
            g2.fillRect(0, 0, VIRTUAL_W, VIRTUAL_H);

            // Bentuk dekoratif ambient
            g2.setColor(new Color(79, 70, 229, 20));
            g2.fillOval(-110, 350, 310, 310);
            g2.setColor(new Color(14, 165, 233, 22));
            g2.fillOval(760, -80, 290, 290);
            g2.setColor(new Color(255, 255, 255, 110));
            g2.fillOval(790, 360, 260, 260);

            g2.setColor(new Color(79, 70, 229, 18));
            for (int y = 30; y < VIRTUAL_H; y += 46)
                for (int x = 30; x < VIRTUAL_W; x += 46)
                    g2.fillOval(x, y, 3, 3);

            // Dekorasi buku
            drawBook(g2, 55, 460, 150, 26, AppTheme.PRIMARY, "A B C");
            drawBook(g2, 65, 432, 140, 26, AppTheme.SECONDARY, "English");
            drawBook(g2, 50, 404, 155, 26, AppTheme.SUCCESS, "Grammar");

            // Balon percakapan
            drawSpeechBubble(g2, 755, 268, 155, 48, "Hello!", AppTheme.PRIMARY);
            drawSpeechBubble(g2, 730, 338, 180, 48, "How are you?", AppTheme.SECONDARY);
            drawSpeechBubble(g2, 750, 408, 160, 48, "Thank you!", AppTheme.ORANGE);

            // Blok alfabet
            drawAlphabetBlock(g2, 390, 456, 62, 'A', AppTheme.PRIMARY, AppTheme.PRIMARY_DARK);
            drawAlphabetBlock(g2, 450, 456, 62, 'B', AppTheme.SECONDARY, AppTheme.SECONDARY_DARK);
            drawAlphabetBlock(g2, 510, 456, 62, 'C', AppTheme.SUCCESS, AppTheme.SUCCESS_DARK);

            // Logo merek Englify
            AppTheme.drawLogoMark(g2, 480 - 28, 38, 56);

            // Badge judul
            String badge = "PLATFORM BELAJAR BAHASA INGGRIS";
            g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
            FontMetrics fb = g2.getFontMetrics();
            int bw = fb.stringWidth(badge) + 34;
            g2.setColor(AppTheme.PRIMARY_SOFT);
            g2.fillRoundRect(480 - bw / 2, 108, bw, 28, 14, 14);
            g2.setColor(AppTheme.PRIMARY);
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(480 - bw / 2, 108, bw - 1, 27, 14, 14);
            g2.setColor(AppTheme.PRIMARY_DARK);
            g2.drawString(badge, 480 - bw / 2 + 17, 127);

            String title = AppTheme.APP_NAME;
            g2.setFont(new Font("Segoe UI", Font.BOLD, 66));
            FontMetrics ft = g2.getFontMetrics();
            int tx = 480 - ft.stringWidth(title) / 2;
            g2.setColor(new Color(30, 27, 75, 28));
            g2.drawString(title, tx + 3, 206);
            g2.setColor(AppTheme.GRADIENT_START);
            g2.drawString(title, tx, 202);

            g2.setColor(AppTheme.GOLD);
            g2.fillRoundRect(480 - 70, 214, 140, 6, 3, 3);

            String sub = "Belajar Bahasa Inggris Jadi Lebih Mudah, Terarah & Menyenangkan";
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            FontMetrics fs = g2.getFontMetrics();
            g2.setColor(AppTheme.TEXT_MUTED);
            g2.drawString(sub, 480 - fs.stringWidth(sub) / 2, 248);

            // Tombol START
            Color btnMain = startHovered ? AppTheme.PRIMARY_HOVER : AppTheme.PRIMARY;
            Color btnShadow = AppTheme.GRADIENT_START;
            g2.setColor(new Color(30, 27, 75, 45));
            g2.fillRoundRect(START_X - 2, START_Y + 5, START_W + 4, START_H, 22, 22);
            g2.setColor(btnShadow);
            g2.fillRoundRect(START_X, START_Y + 6, START_W, START_H - 2, 22, 22);
            g2.setColor(btnMain);
            g2.fillRoundRect(START_X, START_Y, START_W, START_H - 4, 22, 22);
            g2.setColor(new Color(255, 255, 255, 45));
            g2.fillRoundRect(START_X + 14, START_Y + 6, START_W - 28, 13, 8, 8);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 24));
            FontMetrics fm = g2.getFontMetrics();
            String lbl = "MULAI SEKARANG";
            int sx = START_X + (START_W - fm.stringWidth(lbl)) / 2;
            int sy = START_Y + ((START_H - 4 - fm.getHeight()) / 2) + fm.getAscent();
            g2.setColor(new Color(30, 27, 75, 80));
            g2.drawString(lbl, sx + 1, sy + 2);
            g2.setColor(Color.WHITE);
            g2.drawString(lbl, sx, sy);

            // Hati & koin
            for (int i = 0; i < 3; i++)
                drawHeart(g2, 40 + i * 44, 30, 28);
            for (int i = 0; i < 3; i++)
                drawCoin(g2, 790 + i * 44, 44, 14);

            g2.dispose();
        }

        private void drawHeart(Graphics2D g2, int x, int y, int s) {
            Path2D h = new Path2D.Float();
            h.moveTo(x + s * 0.5, y + s * 0.88);
            h.curveTo(x - s * 0.1, y + s * 0.55, x + s * 0.1, y + s * 0.05, x + s * 0.5, y + s * 0.35);
            h.curveTo(x + s * 0.9, y + s * 0.05, x + s * 1.1, y + s * 0.55, x + s * 0.5, y + s * 0.88);
            g2.setColor(AppTheme.RED_ERROR);
            g2.fill(h);
            g2.setColor(AppTheme.RED_DARK);
            g2.setStroke(new BasicStroke(1.8f));
            g2.draw(h);
            g2.setColor(new Color(255, 228, 230, 200));
            g2.fillOval(x + (int) (s * 0.25), y + (int) (s * 0.30), (int) (s * 0.14), (int) (s * 0.10));
        }

        private void drawCoin(Graphics2D g2, int cx, int cy, int r) {
            g2.setColor(new Color(15, 23, 42, 25));
            g2.fillOval(cx - r, cy - r + 3, r * 2, r * 2);
            g2.setColor(AppTheme.ORANGE_DARK);
            g2.fillOval(cx - r - 2, cy - r - 2, (r + 2) * 2, (r + 2) * 2);
            g2.setColor(AppTheme.GOLD);
            g2.fillOval(cx - r, cy - r, r * 2, r * 2);
            g2.setColor(AppTheme.ORANGE);
            g2.setStroke(new BasicStroke(1.8f));
            g2.drawOval(cx - r + 3, cy - r + 3, r * 2 - 6, r * 2 - 6);
            g2.setColor(AppTheme.GOLD_SOFT);
            g2.fillOval(cx - r + 5, cy - r + 5, r * 2 - 12, r * 2 - 12);
            Polygon st = new Polygon();
            for (int i = 0; i < 10; i++) {
                double a = Math.PI * i / 5.0 - Math.PI / 2;
                int rad = (i % 2 == 0) ? (int) (r * 0.45) : (int) (r * 0.20);
                st.addPoint(cx + (int) (Math.cos(a) * rad), cy + (int) (Math.sin(a) * rad));
            }
            g2.setColor(AppTheme.ORANGE_DARK);
            g2.fillPolygon(st);
        }

        private void drawBook(Graphics2D g2, int x, int y, int w, int h, Color color, String label) {
            g2.setColor(new Color(15, 23, 42, 24));
            g2.fillRoundRect(x + 2, y + 3, w, h, 8, 8);
            g2.setColor(color);
            g2.fillRoundRect(x, y, w, h, 8, 8);
            g2.setColor(color.darker());
            g2.fillRoundRect(x, y, 28, h, 8, 8);
            g2.setColor(AppTheme.INPUT_BG);
            g2.fillRect(x + w - 10, y + 3, 7, h - 6);
            g2.setColor(AppTheme.BORDER_DEFAULT);
            for (int py = y + 6; py < y + h - 4; py += 4)
                g2.drawLine(x + w - 10, py, x + w - 3, py);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(label, x + (w - fm.stringWidth(label)) / 2, y + (h - fm.getHeight()) / 2 + fm.getAscent());
        }

        private void drawSpeechBubble(Graphics2D g2, int x, int y, int w, int h, String text, Color accent) {
            g2.setColor(new Color(15, 23, 42, 18));
            g2.fillRoundRect(x + 3, y + 4, w, h, 24, 24);
            Path2D b = new Path2D.Float();
            b.moveTo(x + 24, y);
            b.lineTo(x + w - 24, y);
            b.quadTo(x + w, y, x + w, y + 24);
            b.lineTo(x + w, y + h - 24);
            b.quadTo(x + w, y + h, x + w - 24, y + h);
            b.lineTo(x + 55, y + h);
            b.lineTo(x + 40, y + h + 14);
            b.lineTo(x + 30, y + h);
            b.lineTo(x + 24, y + h);
            b.quadTo(x, y + h, x, y + h - 24);
            b.lineTo(x, y + 24);
            b.quadTo(x, y, x + 24, y);
            b.closePath();
            g2.setColor(AppTheme.CARD_BG);
            g2.fill(b);
            g2.setColor(accent);
            g2.setStroke(new BasicStroke(2.2f));
            g2.draw(b);
            g2.setColor(AppTheme.TEXT_DARK);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 15));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(text, x + (w - fm.stringWidth(text)) / 2,
                    y + ((h - 10) - fm.getHeight()) / 2 + fm.getAscent() + 2);
        }

        private void drawAlphabetBlock(Graphics2D g2, int x, int y, int size, char c, Color bg, Color border) {
            g2.setColor(new Color(15, 23, 42, 22));
            g2.fillRoundRect(x + 3, y + 4, size, size, 12, 12);
            g2.setColor(bg);
            g2.fillRoundRect(x, y, size, size, 12, 12);
            g2.setColor(border);
            g2.setStroke(new BasicStroke(2.5f));
            g2.drawRoundRect(x, y, size, size, 12, 12);
            g2.setColor(new Color(255, 255, 255, 55));
            g2.fillRoundRect(x + 5, y + 5, size - 10, size / 3, 8, 8);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, (int) (size * 0.55)));
            FontMetrics fm = g2.getFontMetrics();
            String s = String.valueOf(c);
            g2.drawString(s, x + (size - fm.stringWidth(s)) / 2, y + (size - fm.getHeight()) / 2 + fm.getAscent());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GameWelcomePage().setVisible(true));
    }
}