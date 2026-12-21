package components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class AdminPage extends JFrame {

    private final LessonCrudPanel lessonPanel;
    private final QuestionCrudPanel questionPanel;
    private final UserCrudPanel userPanel;

    public AdminPage() {
        setTitle(AppTheme.APP_NAME + " - Panel Admin");
        setSize(1150, 720);
        setMinimumSize(new Dimension(920, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(AppTheme.BG_CANVAS);

        // Header bar
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(AppTheme.CARD_BG);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, AppTheme.BORDER_LIGHT),
                new EmptyBorder(14, 20, 14, 20)));

        String adminName = Session.isLoggedIn() ? Session.currentUser.getName() : "Admin";
        JLabel title = new JLabel(AppTheme.APP_NAME + " Admin  •  " + adminName,
                AppTheme.createLogoIcon(34), SwingConstants.LEFT);
        title.setIconTextGap(12);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(AppTheme.TEXT_DARK);
        header.add(title, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);

        JButton previewBtn = AppTheme.createStyledButton("Lihat Peta Belajar",
                AppTheme.PRIMARY_SOFT, new Color(199, 210, 254), AppTheme.PRIMARY_DARK);
        previewBtn.addActionListener(e -> {
            new LevelSelectPage().setVisible(true);
            dispose();
        });

        JButton logoutBtn = AppTheme.createStyledButton("Logout",
                AppTheme.RED_ERROR, AppTheme.RED_DARK, Color.WHITE);
        logoutBtn.addActionListener(e -> {
            Session.logout();
            new LoginPage().setVisible(true);
            dispose();
        });

        actions.add(previewBtn);
        actions.add(logoutBtn);
        header.add(actions, BorderLayout.EAST);

        // Tabbed pane CRUD
        lessonPanel = new LessonCrudPanel();
        questionPanel = new QuestionCrudPanel();
        userPanel = new UserCrudPanel();

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.setBackground(AppTheme.BG_CANVAS);
        tabs.setForeground(AppTheme.TEXT_DARK);
        tabs.setBorder(new EmptyBorder(8, 12, 8, 12));
        tabs.addTab("Pelajaran (Lessons)", lessonPanel);
        tabs.addTab("Soal (Questions)", questionPanel);
        tabs.addTab("Pengguna (Users)", userPanel);

        // Sync lesson dropdown when switching to Question tab
        tabs.addChangeListener(e -> {
            if (tabs.getSelectedComponent() == questionPanel) {
                questionPanel.loadLessons();
            } else if (tabs.getSelectedComponent() == lessonPanel) {
                lessonPanel.loadData();
            } else if (tabs.getSelectedComponent() == userPanel) {
                userPanel.loadData();
            }
        });

        add(header, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AdminPage().setVisible(true));
    }
}
