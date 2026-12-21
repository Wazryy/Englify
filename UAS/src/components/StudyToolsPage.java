package components;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StudyToolsPage extends JFrame {

    private final StudyToolsDAO studyToolsDAO = new StudyToolsDAO();
    private List<StudyToolsDAO.GrammarTip> grammarTips = new ArrayList<>();
    private List<StudyToolsDAO.MistakeEntry> mistakes = new ArrayList<>();
    private List<StudyToolsDAO.WordEntry> wordBank = new ArrayList<>();
    private List<StudyToolsDAO.SpeakPhrase> speakPhrases = new ArrayList<>();

    public StudyToolsPage() {
        setTitle(AppTheme.APP_NAME + " - Alat Belajar");
        setSize(1200, 760);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        loadData();
        setContentPane(new ToolsPanel());
    }

    private void loadData() {
        try {
            grammarTips = studyToolsDAO.getGrammarTips();
            mistakes = studyToolsDAO.getMistakes();
            wordBank = studyToolsDAO.getWordBank();
            speakPhrases = studyToolsDAO.getSpeakPhrases();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat data Alat Belajar:\n" + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private class ToolsPanel extends PagePanel {
        private final String[] TABS = { "Grammar Tips", "Mistake Book", "Word Bank", "Speak & Listen" };

        @Override
        protected void handleClick(String id) {
            if (id.equals("back")) {
                new LevelSelectPage().setVisible(true);
                dispose();
            } else if (id.startsWith("tab_")) {
                Session.activeToolTab = Integer.parseInt(id.substring(4));
                repaint();
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = setupGraphics(g);
            AppTheme.drawNavbar(g2, VW);

            AppTheme.drawBackButton(g2, 48, 84, 160, 36, "← Kembali ke Peta");
            registerHotspot("back", 48, 84, 160, 36);

            g2.setColor(AppTheme.TEXT_DARK);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 28));
            g2.drawString("Alat Belajar", 48, 152);

            // Tabs
            int tabX = 48, tabY = 180, tabW = 250, tabH = 44;
            for (int i = 0; i < TABS.length; i++) {
                int x = tabX + i * (tabW + 12);
                boolean active = i == Session.activeToolTab;
                if (active) {
                    g2.setColor(AppTheme.PRIMARY_DARK);
                    g2.fillRoundRect(x, tabY + 4, tabW, tabH, 12, 12);
                    g2.setColor(AppTheme.PRIMARY);
                    g2.fillRoundRect(x, tabY, tabW, tabH, 12, 12);
                    g2.setColor(Color.WHITE);
                } else {
                    g2.setColor(AppTheme.SURFACE_MUTED);
                    g2.fillRoundRect(x, tabY, tabW, tabH, 12, 12);
                    g2.setColor(AppTheme.BORDER_LIGHT);
                    g2.setStroke(new BasicStroke(1.2f));
                    g2.drawRoundRect(x, tabY, tabW - 1, tabH - 1, 12, 12);
                    g2.setColor(AppTheme.TEXT_DARK);
                }
                g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(TABS[i], x + (tabW - fm.stringWidth(TABS[i])) / 2,
                        tabY + (tabH - fm.getHeight()) / 2 + fm.getAscent());
                registerHotspot("tab_" + i, x, tabY, tabW, tabH);
            }

            // Content card
            AppTheme.drawCard(g2, 48, 240, 1104, 490, 16);
            drawContent(g2, Session.activeToolTab);

            g2.dispose();
        }

        private void drawContent(Graphics2D g2, int tab) {
            int x = 80, y = 280;
            g2.setColor(AppTheme.TEXT_DARK);
            switch (tab) {
                case 0 -> { // Grammar Tips
                    if (grammarTips.isEmpty()) {
                        g2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                        g2.setColor(AppTheme.TEXT_MUTED);
                        g2.drawString("Belum ada data Grammar Tips di database.", x, y);
                        break;
                    }
                    for (StudyToolsDAO.GrammarTip tip : grammarTips) {
                        if (y > 680) break;
                        g2.setColor(AppTheme.TEXT_DARK);
                        g2.setFont(new Font("Segoe UI", Font.BOLD, 20));
                        g2.drawString(tip.title(), x, y);
                        y += 28;
                        g2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                        g2.setColor(AppTheme.TEXT_MUTED);
                        for (String line : tip.content().split("\\r?\\n")) {
                            if (y > 705) break;
                            g2.drawString(line, x, y);
                            y += 24;
                        }
                        y += 18;
                    }
                }
                case 1 -> { // Mistake Book
                    g2.setFont(new Font("Segoe UI", Font.BOLD, 20));
                    g2.drawString("Mistake Book — Kesalahan Umum", x, y);
                    y += 34;
                    if (mistakes.isEmpty()) {
                        g2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                        g2.setColor(AppTheme.TEXT_MUTED);
                        g2.drawString("Belum ada data Mistake Book di database.", x, y);
                        break;
                    }
                    g2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                    for (StudyToolsDAO.MistakeEntry m : mistakes) {
                        if (y > 700) break;
                        g2.setColor(AppTheme.RED_ERROR);
                        g2.drawString("\"" + m.wrongSentence() + "\"  ❌", x, y);
                        g2.setColor(AppTheme.TEXT_MUTED);
                        g2.drawString("→", x + 310, y);
                        g2.setColor(AppTheme.SUCCESS_DARK);
                        g2.drawString("\"" + m.correctSentence() + "\"  ✅", x + 350, y);
                        y += 34;
                    }
                }
                case 2 -> { // Word Bank
                    g2.setFont(new Font("Segoe UI", Font.BOLD, 20));
                    g2.drawString("Word Bank — Kosakata A–Z", x, y);
                    y += 34;
                    if (wordBank.isEmpty()) {
                        g2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                        g2.setColor(AppTheme.TEXT_MUTED);
                        g2.drawString("Belum ada data Word Bank di database.", x, y);
                        break;
                    }
                    for (int i = 0; i < wordBank.size(); i++) {
                        StudyToolsDAO.WordEntry w = wordBank.get(i);
                        int col = i % 2;
                        int cx = x + col * 500;
                        int cy = y + (i / 2) * 34;
                        if (cy > 700) break;
                        g2.setColor(AppTheme.SECONDARY_DARK);
                        g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
                        g2.drawString(w.word(), cx, cy);
                        g2.setColor(AppTheme.TEXT_MUTED);
                        g2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                        g2.drawString("= " + w.meaning(), cx + 180, cy);
                    }
                }
                case 3 -> { // Speak & Listen
                    g2.setFont(new Font("Segoe UI", Font.BOLD, 20));
                    g2.drawString("Speak & Listen — Latihan Pelafalan", x, y);
                    y += 30;
                    g2.setColor(AppTheme.TEXT_MUTED);
                    g2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                    g2.drawString("Baca kalimat berikut dengan suara lantang lalu cocokkan artinya:", x, y);
                    y += 34;
                    if (speakPhrases.isEmpty()) {
                        g2.drawString("Belum ada data Speak & Listen di database.", x, y);
                        break;
                    }
                    for (StudyToolsDAO.SpeakPhrase p : speakPhrases) {
                        if (y > 690) break;
                        g2.setColor(AppTheme.TEXT_DARK);
                        g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
                        g2.drawString("\"" + p.phrase() + "\"", x, y);
                        y += 22;
                        g2.setColor(AppTheme.TEXT_MUTED);
                        g2.setFont(new Font("Segoe UI", Font.ITALIC, 13));
                        g2.drawString("→ " + p.translation(), x + 20, y);
                        y += 32;
                    }
                }
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StudyToolsPage().setVisible(true));
    }
}
