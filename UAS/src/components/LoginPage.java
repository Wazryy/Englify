package components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.sql.SQLException;

public class LoginPage extends JFrame {

    // Mengacu pada palet terpadu Englify di AppTheme
    private static final Color PRIMARY_COLOR = AppTheme.PRIMARY;
    private static final Color PRIMARY_HOVER = AppTheme.PRIMARY_HOVER;
    private static final Color GRADIENT_START = AppTheme.GRADIENT_START;
    private static final Color GRADIENT_END = AppTheme.GRADIENT_END;
    private static final Color TEXT_DARK = AppTheme.TEXT_DARK;
    private static final Color TEXT_MUTED = AppTheme.TEXT_MUTED;
    private static final Color BORDER_DEFAULT = AppTheme.BORDER_DEFAULT;
    private static final Color INPUT_BG = AppTheme.INPUT_BG;

    private final UserDAO userDAO = new UserDAO();
    private ModernTextField emailField;
    private ModernPasswordField passwordField;

    public LoginPage() {
        setTitle(AppTheme.APP_NAME + " - Masuk");
        setSize(860, 520);
        setMinimumSize(new Dimension(760, 480));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(1, 2));

        // ================= PANEL KIRI (Form Sign In) =================
        JPanel leftWrapper = new JPanel(new GridBagLayout());
        leftWrapper.setBackground(Color.WHITE);

        JPanel formContainer = new JPanel();
        formContainer.setBackground(Color.WHITE);
        formContainer.setLayout(new BoxLayout(formContainer, BoxLayout.Y_AXIS));
        formContainer.setPreferredSize(new Dimension(320, 420));

        JLabel brandLabel = new JLabel(AppTheme.APP_NAME, AppTheme.createLogoIcon(30), SwingConstants.LEFT);
        brandLabel.setIconTextGap(10);
        brandLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        brandLabel.setForeground(TEXT_DARK);
        brandLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel signInLabel = new JLabel("Selamat Datang");
        signInLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        signInLabel.setForeground(TEXT_DARK);
        signInLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Masuk ke akun " + AppTheme.APP_NAME + " Anda untuk melanjutkan");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitleLabel.setForeground(TEXT_MUTED);
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel emailLabel = new JLabel("Email");
        emailLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        emailLabel.setForeground(TEXT_DARK);
        emailLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        emailField = new ModernTextField("nama@email.com");
        emailField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        emailField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        passwordLabel.setForeground(TEXT_DARK);
        passwordLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        passwordField = new ModernPasswordField("Masukkan password");
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Baris Lupa Password
        JPanel forgotPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        forgotPanel.setBackground(Color.WHITE);
        forgotPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        forgotPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel forgotLabel = new JLabel("Lupa password?");
        forgotLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        forgotLabel.setForeground(PRIMARY_COLOR);
        forgotLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        forgotLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                JOptionPane.showMessageDialog(LoginPage.this, "Fitur reset password dikirim ke email Anda.");
            }
        });
        forgotPanel.add(forgotLabel);

        ModernButton loginButton = new ModernButton("Masuk", PRIMARY_COLOR, PRIMARY_HOVER, Color.WHITE, false);
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginButton.addActionListener(e -> handleLogin());

        // Menyusun komponen ke formContainer
        formContainer.add(brandLabel);
        formContainer.add(Box.createRigidArea(new Dimension(0, 18)));
        formContainer.add(signInLabel);
        formContainer.add(Box.createRigidArea(new Dimension(0, 6)));
        formContainer.add(subtitleLabel);
        formContainer.add(Box.createRigidArea(new Dimension(0, 28)));
        formContainer.add(emailLabel);
        formContainer.add(Box.createRigidArea(new Dimension(0, 6)));
        formContainer.add(emailField);
        formContainer.add(Box.createRigidArea(new Dimension(0, 16)));
        formContainer.add(passwordLabel);
        formContainer.add(Box.createRigidArea(new Dimension(0, 6)));
        formContainer.add(passwordField);
        formContainer.add(Box.createRigidArea(new Dimension(0, 8)));
        formContainer.add(forgotPanel);
        formContainer.add(Box.createRigidArea(new Dimension(0, 22)));
        formContainer.add(loginButton);

        leftWrapper.add(formContainer);

        // ================= PANEL KANAN (Gradasi Modern) =================
        GradientPanel rightPanel = new GradientPanel();
        rightPanel.setLayout(new GridBagLayout());

        JPanel rightContent = new JPanel();
        rightContent.setOpaque(false);
        rightContent.setLayout(new BoxLayout(rightContent, BoxLayout.Y_AXIS));
        rightContent.setBorder(new EmptyBorder(0, 40, 0, 40));

        JLabel welcomeLabel = new JLabel("Halo, Teman!");
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        welcomeLabel.setForeground(Color.WHITE);
        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel descLabel = new JLabel(
                "<html><div style='text-align: center;'>Belum punya akun? Daftarkan diri Anda<br>dan mulai belajar bahasa Inggris di "
                        + AppTheme.APP_NAME + ".</div></html>");
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        descLabel.setForeground(AppTheme.PRIMARY_SOFT);
        descLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        descLabel.setHorizontalAlignment(SwingConstants.CENTER);

        ModernButton signUpButton = new ModernButton("Daftar Sekarang", new Color(255, 255, 255, 25),
                new Color(255, 255, 255, 55), Color.WHITE, true);
        signUpButton.setPreferredSize(new Dimension(180, 42));
        signUpButton.setMaximumSize(new Dimension(180, 42));
        signUpButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        signUpButton.addActionListener(e -> {
            new RegisterPage().setVisible(true);
            dispose();
        });

        rightContent.add(welcomeLabel);
        rightContent.add(Box.createRigidArea(new Dimension(0, 14)));
        rightContent.add(descLabel);
        rightContent.add(Box.createRigidArea(new Dimension(0, 28)));
        rightContent.add(signUpButton);

        rightPanel.add(rightContent);

        add(leftWrapper);
        add(rightPanel);
    }

    private void handleLogin() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Email dan Password tidak boleh kosong!", "Peringatan",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            User user = userDAO.login(email, password);
            if (user == null) {
                JOptionPane.showMessageDialog(this, "Email atau Password salah!", "Login Gagal",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            Session.currentUser = user;
            if (user.isAdmin()) {
                new AdminPage().setVisible(true);
            } else {
                new LevelSelectPage().setVisible(true);
            }
            dispose();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal terhubung ke database:\n" + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ==================== KOMPONEN KUSTOM MODERN ====================

    // 1. Panel Gradasi dengan Dekorasi Lingkaran Halus
    private static class GradientPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            GradientPaint gp = new GradientPaint(0, 0, GRADIENT_START, getWidth(), getHeight(), GRADIENT_END);
            g2.setPaint(gp);
            g2.fillRect(0, 0, getWidth(), getHeight());

            // Aksen lingkaran transparan untuk estetika modern
            g2.setColor(new Color(255, 255, 255, 18));
            g2.fillOval(getWidth() - 160, -60, 260, 260);
            g2.fillOval(-80, getHeight() - 180, 280, 280);
            g2.dispose();
        }
    }

    // 2. TextField Rounded dengan Placeholder & Focus Highlight
    private static class ModernTextField extends JTextField {
        private final String placeholder;
        private boolean isFocused = false;
        private final int radius = 12;

        public ModernTextField(String placeholder) {
            this.placeholder = placeholder;
            setOpaque(false);
            setFont(new Font("Segoe UI", Font.PLAIN, 14));
            setForeground(TEXT_DARK);
            setCaretColor(PRIMARY_COLOR);
            setBorder(new EmptyBorder(8, 14, 8, 14));

            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    isFocused = true;
                    repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    isFocused = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(isFocused ? Color.WHITE : INPUT_BG);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, radius, radius));

            super.paintComponent(g);

            // Gambar placeholder jika kosong
            if (getText().isEmpty() && !isFocused) {
                g2.setColor(TEXT_MUTED);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(placeholder, 14, y);
            }
            g2.dispose();
        }

        @Override
        protected void paintBorder(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isFocused ? PRIMARY_COLOR : BORDER_DEFAULT);
            g2.setStroke(new BasicStroke(isFocused ? 1.8f : 1.2f));
            g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 2f, getHeight() - 2f, radius, radius));
            g2.dispose();
        }
    }

    // 3. PasswordField Rounded dengan Tombol Show/Hide Password
    private static class ModernPasswordField extends JPanel {
        private final JPasswordField passField;
        private final String placeholder;
        private boolean isFocused = false;
        private boolean isVisible = false;
        private final int radius = 12;

        public ModernPasswordField(String placeholder) {
            this.placeholder = placeholder;
            setOpaque(false);
            setLayout(new BorderLayout());
            setBorder(new EmptyBorder(2, 14, 2, 10));

            passField = new JPasswordField() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    if (getPassword().length == 0 && !isFocused) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(TEXT_MUTED);
                        g2.setFont(getFont());
                        FontMetrics fm = g2.getFontMetrics();
                        int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                        g2.drawString(placeholder, 0, y);
                        g2.dispose();
                    }
                }
            };
            passField.setOpaque(false);
            passField.setBorder(null);
            passField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            passField.setForeground(TEXT_DARK);
            passField.setCaretColor(PRIMARY_COLOR);
            passField.setEchoChar('•');

            passField.addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    isFocused = true;
                    repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    isFocused = false;
                    repaint();
                }
            });

            JLabel toggleLabel = new JLabel("Lihat");
            toggleLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
            toggleLabel.setForeground(TEXT_MUTED);
            toggleLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
            toggleLabel.setBorder(new EmptyBorder(0, 8, 0, 4));
            toggleLabel.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    isVisible = !isVisible;
                    passField.setEchoChar(isVisible ? (char) 0 : '•');
                    toggleLabel.setText(isVisible ? "Tutup" : "Lihat");
                    toggleLabel.setForeground(isVisible ? PRIMARY_COLOR : TEXT_MUTED);
                }
            });

            add(passField, BorderLayout.CENTER);
            add(toggleLabel, BorderLayout.EAST);
        }

        public char[] getPassword() {
            return passField.getPassword();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(isFocused ? Color.WHITE : INPUT_BG);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, radius, radius));

            g2.setColor(isFocused ? PRIMARY_COLOR : BORDER_DEFAULT);
            g2.setStroke(new BasicStroke(isFocused ? 1.8f : 1.2f));
            g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 2f, getHeight() - 2f, radius, radius));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // 4. Tombol Rounded dengan Efek Hover
    private static class ModernButton extends JButton {
        private final Color normalColor;
        private final Color hoverColor;
        private final boolean hasBorder;
        private Color currentColor;
        private final int radius = 12;

        public ModernButton(String text, Color normalColor, Color hoverColor, Color textColor, boolean hasBorder) {
            super(text);
            this.normalColor = normalColor;
            this.hoverColor = hoverColor;
            this.currentColor = normalColor;
            this.hasBorder = hasBorder;

            setFont(new Font("Segoe UI", Font.BOLD, 14));
            setForeground(textColor);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    currentColor = hoverColor;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    currentColor = normalColor;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(currentColor);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), radius, radius));

            if (hasBorder) {
                g2.setColor(new Color(255, 255, 255, 180));
                g2.setStroke(new BasicStroke(1.5f));
                g2.draw(new RoundRectangle2D.Float(1f, 1f, getWidth() - 2f, getHeight() - 2f, radius, radius));
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static void main(String[] args) {
        // Mengaktifkan anti-aliasing teks agar font terlihat tajam
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        SwingUtilities.invokeLater(() -> {
            new LoginPage().setVisible(true);
        });
    }

}