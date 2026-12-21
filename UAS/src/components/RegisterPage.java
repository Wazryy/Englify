package components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.sql.SQLException;

public class RegisterPage extends JFrame {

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
    private ModernTextField nameField;
    private ModernTextField emailField;
    private ModernPasswordField passwordField;
    private ModernPasswordField confirmPasswordField;

    public RegisterPage() {
        setTitle(AppTheme.APP_NAME + " - Daftar Akun");
        setSize(880, 580);
        setMinimumSize(new Dimension(780, 540));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(1, 2));

        // ================= PANEL KIRI (Gradasi Modern) =================
        GradientPanel leftPanel = new GradientPanel();
        leftPanel.setLayout(new GridBagLayout());

        JPanel leftContent = new JPanel();
        leftContent.setOpaque(false);
        leftContent.setLayout(new BoxLayout(leftContent, BoxLayout.Y_AXIS));
        leftContent.setBorder(new EmptyBorder(0, 40, 0, 40));

        JLabel welcomeLabel = new JLabel("Sudah Punya Akun?");
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 30));
        welcomeLabel.setForeground(Color.WHITE);
        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel descLabel = new JLabel(
                "<html><div style='text-align: center;'>Masuk kembali menggunakan akun Anda<br>untuk melanjutkan belajar di "
                        + AppTheme.APP_NAME + ".</div></html>");
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        descLabel.setForeground(AppTheme.PRIMARY_SOFT);
        descLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        descLabel.setHorizontalAlignment(SwingConstants.CENTER);

        ModernButton signInButton = new ModernButton("Masuk Sekarang", new Color(255, 255, 255, 25),
                new Color(255, 255, 255, 55), Color.WHITE, true);
        signInButton.setPreferredSize(new Dimension(180, 42));
        signInButton.setMaximumSize(new Dimension(180, 42));
        signInButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        signInButton.addActionListener(e -> {
            new LoginPage().setVisible(true);
            dispose();
        });

        leftContent.add(welcomeLabel);
        leftContent.add(Box.createRigidArea(new Dimension(0, 14)));
        leftContent.add(descLabel);
        leftContent.add(Box.createRigidArea(new Dimension(0, 28)));
        leftContent.add(signInButton);

        leftPanel.add(leftContent);

        // ================= PANEL KANAN (Form Register) =================
        JPanel rightWrapper = new JPanel(new GridBagLayout());
        rightWrapper.setBackground(Color.WHITE);

        JPanel formContainer = new JPanel();
        formContainer.setBackground(Color.WHITE);
        formContainer.setLayout(new BoxLayout(formContainer, BoxLayout.Y_AXIS));
        formContainer.setPreferredSize(new Dimension(330, 505));

        JLabel brandLabel = new JLabel(AppTheme.APP_NAME, AppTheme.createLogoIcon(28), SwingConstants.LEFT);
        brandLabel.setIconTextGap(10);
        brandLabel.setFont(new Font("Segoe UI", Font.BOLD, 19));
        brandLabel.setForeground(TEXT_DARK);
        brandLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel registerLabel = new JLabel("Buat Akun Baru");
        registerLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        registerLabel.setForeground(TEXT_DARK);
        registerLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Lengkapi data diri Anda untuk mulai belajar");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitleLabel.setForeground(TEXT_MUTED);
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel nameLabel = new JLabel("Nama Lengkap");
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        nameLabel.setForeground(TEXT_DARK);
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        nameField = new ModernTextField("Masukkan nama lengkap");
        nameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        nameField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel emailLabel = new JLabel("Email");
        emailLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        emailLabel.setForeground(TEXT_DARK);
        emailLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        emailField = new ModernTextField("nama@email.com");
        emailField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        emailField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        passwordLabel.setForeground(TEXT_DARK);
        passwordLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        passwordField = new ModernPasswordField("Minimal 8 karakter");
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel confirmLabel = new JLabel("Konfirmasi Password");
        confirmLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        confirmLabel.setForeground(TEXT_DARK);
        confirmLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        confirmPasswordField = new ModernPasswordField("Ulangi password");
        confirmPasswordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        confirmPasswordField.setAlignmentX(Component.LEFT_ALIGNMENT);

        ModernButton registerButton = new ModernButton("Daftar", PRIMARY_COLOR, PRIMARY_HOVER, Color.WHITE, false);
        registerButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        registerButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        registerButton.addActionListener(e -> handleRegister());

        // Menyusun komponen ke formContainer
        formContainer.add(brandLabel);
        formContainer.add(Box.createRigidArea(new Dimension(0, 14)));
        formContainer.add(registerLabel);
        formContainer.add(Box.createRigidArea(new Dimension(0, 6)));
        formContainer.add(subtitleLabel);
        formContainer.add(Box.createRigidArea(new Dimension(0, 22)));
        formContainer.add(nameLabel);
        formContainer.add(Box.createRigidArea(new Dimension(0, 5)));
        formContainer.add(nameField);
        formContainer.add(Box.createRigidArea(new Dimension(0, 14)));
        formContainer.add(emailLabel);
        formContainer.add(Box.createRigidArea(new Dimension(0, 5)));
        formContainer.add(emailField);
        formContainer.add(Box.createRigidArea(new Dimension(0, 14)));
        formContainer.add(passwordLabel);
        formContainer.add(Box.createRigidArea(new Dimension(0, 5)));
        formContainer.add(passwordField);
        formContainer.add(Box.createRigidArea(new Dimension(0, 14)));
        formContainer.add(confirmLabel);
        formContainer.add(Box.createRigidArea(new Dimension(0, 5)));
        formContainer.add(confirmPasswordField);
        formContainer.add(Box.createRigidArea(new Dimension(0, 24)));
        formContainer.add(registerButton);

        rightWrapper.add(formContainer);

        add(leftPanel);
        add(rightWrapper);
    }

    private void handleRegister() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());

        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua kolom wajib diisi!", "Peringatan",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!email.contains("@") || !email.contains(".")) {
            JOptionPane.showMessageDialog(this, "Format email tidak valid!", "Peringatan",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (password.length() < 8) {
            JOptionPane.showMessageDialog(this, "Password minimal harus 8 karakter!", "Peringatan",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "Konfirmasi password tidak cocok!", "Peringatan",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            if (userDAO.emailExists(email)) {
                JOptionPane.showMessageDialog(this, "Email sudah terdaftar! Silakan gunakan email lain.",
                        "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }
            User user = userDAO.register(name, email, password);
            Session.currentUser = user;
            JOptionPane.showMessageDialog(this,
                    "Registrasi berhasil untuk " + user.getName() + "!\nSelamat datang di " + AppTheme.APP_NAME + ".",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
            new LevelSelectPage().setVisible(true);
            dispose();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal melakukan registrasi:\n" + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ==================== KOMPONEN KUSTOM MODERN ====================

    private static class GradientPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            GradientPaint gp = new GradientPaint(0, 0, GRADIENT_START, getWidth(), getHeight(), GRADIENT_END);
            g2.setPaint(gp);
            g2.fillRect(0, 0, getWidth(), getHeight());

            // Aksen lingkaran transparan
            g2.setColor(new Color(255, 255, 255, 18));
            g2.fillOval(-70, -70, 260, 260);
            g2.fillOval(getWidth() - 170, getHeight() - 170, 280, 280);
            g2.dispose();
        }
    }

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
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        SwingUtilities.invokeLater(() -> {
            new RegisterPage().setVisible(true);
        });
    }
}