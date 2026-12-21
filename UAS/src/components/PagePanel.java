package components;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public abstract class PagePanel extends JPanel {
    protected static final int VW = 1200;
    protected static final int VH = 760;
    protected final List<Hotspot> hotspots = new ArrayList<>();

    public PagePanel() {
        setBackground(AppTheme.BG_CANVAS);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                String id = findHit(e.getX(), e.getY());
                if (id != null)
                    handleClick(id);
            }
        });
        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                boolean hit = findHit(e.getX(), e.getY()) != null;
                setCursor(hit ? new Cursor(Cursor.HAND_CURSOR) : new Cursor(Cursor.DEFAULT_CURSOR));
            }
        });
    }

    private String findHit(int mx, int my) {
        double scale = Math.min(getWidth() / (double) VW, getHeight() / (double) VH);
        int drawW = (int) (VW * scale);
        int drawH = (int) (VH * scale);
        int ox = (getWidth() - drawW) / 2;
        int oy = (getHeight() - drawH) / 2;
        double vx = (mx - ox) / scale;
        double vy = (my - oy) / scale;
        for (int i = hotspots.size() - 1; i >= 0; i--) {
            if (hotspots.get(i).bounds.contains(vx, vy))
                return hotspots.get(i).id;
        }
        return null;
    }

    protected void registerHotspot(String id, int x, int y, int w, int h) {
        hotspots.add(new Hotspot(id, new Rectangle(x, y, w, h)));
    }

    protected Graphics2D setupGraphics(Graphics g) {
        hotspots.clear();
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setColor(AppTheme.BG_CANVAS);
        g2.fillRect(0, 0, getWidth(), getHeight());
        double scale = Math.min(getWidth() / (double) VW, getHeight() / (double) VH);
        int drawW = (int) (VW * scale);
        int drawH = (int) (VH * scale);
        int ox = (getWidth() - drawW) / 2;
        int oy = (getHeight() - drawH) / 2;
        g2.translate(ox, oy);
        g2.scale(scale, scale);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g2;
    }

    protected abstract void handleClick(String id);

    protected static class Hotspot {
        final String id;
        final Rectangle bounds;

        Hotspot(String id, Rectangle b) {
            this.id = id;
            this.bounds = b;
        }
    }
}