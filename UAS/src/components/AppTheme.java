package components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Sistem desain terpadu untuk aplikasi Englify.
 * Seluruh halaman menggunakan palet warna, tipografi, dan komponen dari kelas ini.
 */
public class AppTheme {
    public static final String APP_NAME = "Englify";

    // Permukaan & Netral (Slate)
    public static final Color BG_CANVAS = new Color(244, 246, 251);
    public static final Color CARD_BG = Color.WHITE;
    public static final Color INPUT_BG = new Color(248, 250, 252);
    public static final Color SURFACE_MUTED = new Color(241, 245, 249);
    public static final Color BORDER_LIGHT = new Color(226, 232, 240);
    public static final Color BORDER_DEFAULT = new Color(203, 213, 225);

    // Warna Merek Utama (Indigo)
    public static final Color PRIMARY = new Color(79, 70, 229);        // Indigo 600
    public static final Color PRIMARY_HOVER = new Color(67, 56, 202);  // Indigo 700
    public static final Color PRIMARY_DARK = new Color(55, 48, 163);   // Indigo 800
    public static final Color PRIMARY_SOFT = new Color(224, 231, 255); // Indigo 100
    public static final Color GRADIENT_START = new Color(30, 27, 75);  // Deep Indigo
    public static final Color GRADIENT_END = new Color(79, 70, 229);   // Vibrant Indigo

    // Warna Sekunder (Sky Blue)
    public static final Color SECONDARY = new Color(14, 165, 233);     // Sky 500
    public static final Color SECONDARY_DARK = new Color(2, 132, 199); // Sky 600
    public static final Color SECONDARY_SOFT = new Color(224, 242, 254);

    // Warna Semantik (Sukses, Peringatan/XP, Error)
    public static final Color SUCCESS = new Color(16, 185, 129);       // Emerald 500
    public static final Color SUCCESS_DARK = new Color(5, 150, 105);   // Emerald 600
    public static final Color SUCCESS_SOFT = new Color(209, 250, 229); // Emerald 100

    public static final Color ORANGE = new Color(245, 158, 11);        // Amber 500
    public static final Color ORANGE_DARK = new Color(217, 119, 6);    // Amber 600
    public static final Color GOLD = new Color(251, 191, 36);          // Amber 400
    public static final Color GOLD_SOFT = new Color(254, 243, 199);    // Amber 100

    public static final Color LOCKED_GRAY = new Color(226, 232, 240);
    public static final Color LOCKED_DARK = new Color(148, 163, 184);

    public static final Color TEXT_DARK = new Color(15, 23, 42);       // Slate 900
    public static final Color TEXT_MUTED = new Color(100, 116, 139);   // Slate 500

    public static final Color RED_ERROR = new Color(225, 29, 72);      // Rose 600
    public static final Color RED_DARK = new Color(190, 18, 60);       // Rose 700
    public static final Color RED_SOFT = new Color(255, 228, 230);     // Rose 100

    private AppTheme() {
    }

    public static void drawCard(Graphics2D g2, int x, int y, int w, int h, int r) {
        g2.setColor(new Color(15, 23, 42, 10));
        g2.fillRoundRect(x, y + 3, w, h, r, r);
        g2.setColor(CARD_BG);
        g2.fillRoundRect(x, y, w, h, r, r);
        g2.setColor(BORDER_LIGHT);
        g2.setStroke(new BasicStroke(1.3f));
        g2.drawRoundRect(x, y, w - 1, h - 1, r, r);
    }

    public static void drawButton(Graphics2D g2, int x, int y, int w, int h, String text, Color main, Color dark) {
        g2.setColor(dark);
        g2.fillRoundRect(x, y + 4, w, h, 14, 14);
        g2.setColor(main);
        g2.fillRoundRect(x, y, w, h, 14, 14);
        g2.setColor(new Color(255, 255, 255, 35));
        g2.fillRoundRect(x + 2, y + 2, w - 4, Math.max(8, h / 3), 12, 12);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
        FontMetrics fm = g2.getFontMetrics();
        int tx = x + (w - fm.stringWidth(text)) / 2;
        int ty = y + (h - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(text, tx, ty);
    }

    public static void drawGhostButton(Graphics2D g2, int x, int y, int w, int h, String text) {
        g2.setColor(SURFACE_MUTED);
        g2.fillRoundRect(x, y, w, h, 12, 12);
        g2.setColor(BORDER_DEFAULT);
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawRoundRect(x, y, w - 1, h - 1, 12, 12);
        g2.setColor(TEXT_DARK);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
        FontMetrics fm = g2.getFontMetrics();
        int tx = x + (w - fm.stringWidth(text)) / 2;
        int ty = y + (h - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(text, tx, ty);
    }

    public static void drawPill(Graphics2D g2, int x, int y, int w, int h, String text, boolean active) {
        if (active) {
            g2.setColor(PRIMARY_SOFT);
            g2.fillRoundRect(x, y, w, h, 16, 16);
            g2.setColor(PRIMARY);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(x, y, w - 1, h - 1, 16, 16);
            g2.setColor(PRIMARY_DARK);
        } else {
            g2.setColor(SURFACE_MUTED);
            g2.fillRoundRect(x, y, w, h, 16, 16);
            g2.setColor(TEXT_MUTED);
        }
        g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(text, x + (w - fm.stringWidth(text)) / 2, y + (h - fm.getHeight()) / 2 + fm.getAscent());
    }

    public static void drawProgressBar(Graphics2D g2, int x, int y, int w, int h, float frac, Color fill) {
        g2.setColor(BORDER_LIGHT);
        g2.fillRoundRect(x, y, w, h, h, h);
        float clamped = Math.max(0f, Math.min(1f, frac));
        if (clamped > 0f) {
            int fw = Math.max(h, (int) (w * clamped));
            g2.setColor(fill);
            g2.fillRoundRect(x, y, fw, h, h, h);
        }
    }

    /**
     * Logo merek Englify: lencana rounded gradasi indigo dengan huruf "E" modern & aksen bintang kecil.
     */
    public static void drawLogoMark(Graphics2D g2, int x, int y, int s) {
        int r = Math.max(8, (int) (s * 0.30));
        GradientPaint gp = new GradientPaint(x, y, GRADIENT_START, x + s, y + s, PRIMARY);
        g2.setPaint(gp);
        g2.fillRoundRect(x, y, s, s, r, r);

        // Kilau tipis di bagian atas
        g2.setColor(new Color(255, 255, 255, 32));
        g2.fillRoundRect(x + 2, y + 2, s - 4, Math.max(4, s / 2 - 2), r, r);

        // Huruf E
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Segoe UI", Font.BOLD, Math.max(14, (int) (s * 0.62))));
        FontMetrics fm = g2.getFontMetrics();
        String letter = "E";
        int tx = x + (s - fm.stringWidth(letter)) / 2;
        int ty = y + (s - fm.getHeight()) / 2 + fm.getAscent() - 1;
        g2.drawString(letter, tx, ty);

        // Titik aksen emas di sudut kanan atas huruf
        int dot = Math.max(4, (int) (s * 0.16));
        g2.setColor(GOLD);
        g2.fillOval(x + s - dot - Math.max(3, s / 9), y + Math.max(3, s / 9), dot, dot);
    }

    public static void drawAvatar(Graphics2D g2, int x, int y, int d, String initial) {
        GradientPaint gp = new GradientPaint(x, y, PRIMARY, x + d, y + d, SECONDARY);
        g2.setPaint(gp);
        g2.fillOval(x, y, d, d);
        g2.setColor(new Color(255, 255, 255, 190));
        g2.setStroke(new BasicStroke(2f));
        g2.drawOval(x + 1, y + 1, d - 2, d - 2);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Segoe UI", Font.BOLD, Math.max(14, (int) (d * 0.44))));
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(initial, x + (d - fm.stringWidth(initial)) / 2, y + (d - fm.getHeight()) / 2 + fm.getAscent());
    }

    public static void drawNavbar(Graphics2D g2, int vw) {
        g2.setColor(CARD_BG);
        g2.fillRect(0, 0, vw, 68);
        g2.setColor(BORDER_LIGHT);
        g2.fillRect(0, 66, vw, 2);
        drawLogoMark(g2, 30, 15, 38);
        g2.setColor(TEXT_DARK);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 22));
        g2.drawString(APP_NAME, 78, 42);
    }

    public static void drawBackButton(Graphics2D g2, int x, int y, int w, int h, String label) {
        g2.setColor(CARD_BG);
        g2.fillRoundRect(x, y, w, h, 12, 12);
        g2.setColor(BORDER_DEFAULT);
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawRoundRect(x, y, w - 1, h - 1, 12, 12);
        g2.setColor(TEXT_DARK);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(label, x + (w - fm.stringWidth(label)) / 2, y + (h - fm.getHeight()) / 2 + fm.getAscent());
    }

    /**
     * Membuat komponen JButton bergaya Englify untuk halaman Admin/CRUD berbasis Swing.
     */
    public static JButton createStyledButton(String text, Color bg, Color hover, Color fg) {
        JButton btn = new JButton(text) {
            private Color current = bg;
            {
                setFont(new Font("Segoe UI", Font.BOLD, 12));
                setForeground(fg);
                setContentAreaFilled(false);
                setFocusPainted(false);
                setBorderPainted(false);
                setOpaque(false);
                setBorder(new EmptyBorder(8, 16, 8, 16));
                setCursor(new Cursor(Cursor.HAND_CURSOR));
                addMouseListener(new java.awt.event.MouseAdapter() {
                    @Override
                    public void mouseEntered(java.awt.event.MouseEvent e) {
                        current = hover;
                        repaint();
                    }

                    @Override
                    public void mouseExited(java.awt.event.MouseEvent e) {
                        current = bg;
                        repaint();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(current);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                if (bg.equals(SURFACE_MUTED) || bg.equals(Color.WHITE)) {
                    g2.setColor(BORDER_DEFAULT);
                    g2.setStroke(new BasicStroke(1.1f));
                    g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1.5f, getHeight() - 1.5f, 10, 10));
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        return btn;
    }

    /**
     * Menerapkan gaya tabel Englify (header indigo lembut, baris bergantian, warna seleksi seragam).
     */
    public static void styleTable(JTable table) {
        table.setRowHeight(32);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setForeground(TEXT_DARK);
        table.setBackground(Color.WHITE);
        table.setGridColor(BORDER_LIGHT);
        table.setShowVerticalLines(false);
        table.setSelectionBackground(PRIMARY_SOFT);
        table.setSelectionForeground(PRIMARY_DARK);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBackground(PRIMARY);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 36));
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                if (isSelected) {
                    c.setBackground(PRIMARY_SOFT);
                    c.setForeground(PRIMARY_DARK);
                } else {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : INPUT_BG);
                    c.setForeground(TEXT_DARK);
                }
                return c;
            }
        };
        table.setDefaultRenderer(Object.class, cellRenderer);
    }

    /**
     * Ikon kecil Swing untuk logo Englify di header JPanel (seperti AdminPage).
     */
    public static Icon createLogoIcon(int size) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                drawLogoMark(g2, x, y, size);
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return size;
            }

            @Override
            public int getIconHeight() {
                return size;
            }
        };
    }
}
