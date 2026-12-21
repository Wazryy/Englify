package components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserCrudPanel extends JPanel {
    private final UserDAO userDAO = new UserDAO();
    private final DefaultTableModel model;
    private final JTable table;
    private List<User> users = new ArrayList<>();

    public UserCrudPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(16, 16, 16, 16));
        setBackground(AppTheme.BG_CANVAS);

        String[] cols = { "ID", "Nama", "Email", "XP", "Role", "Dibuat" };
        model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        AppTheme.styleTable(table);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        toolbar.setOpaque(false);

        JButton editBtn = AppTheme.createStyledButton("Edit", AppTheme.SECONDARY, AppTheme.SECONDARY_DARK, Color.WHITE);
        JButton deleteBtn = AppTheme.createStyledButton("Hapus", AppTheme.RED_ERROR, AppTheme.RED_DARK, Color.WHITE);
        JButton refreshBtn = AppTheme.createStyledButton("Refresh", AppTheme.SURFACE_MUTED, AppTheme.BORDER_LIGHT,
                AppTheme.TEXT_DARK);

        editBtn.addActionListener(e -> editSelected());
        deleteBtn.addActionListener(e -> deleteSelected());
        refreshBtn.addActionListener(e -> loadData());

        toolbar.add(editBtn);
        toolbar.add(deleteBtn);
        toolbar.add(refreshBtn);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER_LIGHT));
        scroll.getViewport().setBackground(Color.WHITE);

        add(toolbar, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        loadData();
    }

    public void loadData() {
        try {
            users = userDAO.findAll();
            model.setRowCount(0);
            for (User u : users) {
                model.addRow(new Object[] {
                        u.getId(), u.getName(), u.getEmail(), u.getXp(), u.getRole(),
                        u.getCreatedAt() != null ? u.getCreatedAt().toString() : "-"
                });
            }
        } catch (SQLException e) {
            showError("Gagal memuat data pengguna", e);
        }
    }

    private void editSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih pengguna yang ingin diedit.",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        User target = users.get(row);

        JTextField nameField = new JTextField(target.getName());
        JTextField emailField = new JTextField(target.getEmail());
        JTextField xpField = new JTextField(String.valueOf(target.getXp()));
        JComboBox<String> roleBox = new JComboBox<>(new String[] { "user", "admin" });
        roleBox.setSelectedItem(target.getRole());
        JPasswordField newPassField = new JPasswordField();

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Nama:"));
        form.add(nameField);
        form.add(new JLabel("Email:"));
        form.add(emailField);
        form.add(new JLabel("XP:"));
        form.add(xpField);
        form.add(new JLabel("Role:"));
        form.add(roleBox);
        form.add(new JLabel("Password Baru (opsional):"));
        form.add(newPassField);

        int res = JOptionPane.showConfirmDialog(
                this, form, "Edit Pengguna", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) {
            return;
        }

        String name = nameField.getText().trim();
        String email = emailField.getText().trim().toLowerCase();
        String newPass = new String(newPassField.getPassword());
        if (name.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama dan email tidak boleh kosong.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!newPass.isEmpty() && newPass.length() < 8) {
            JOptionPane.showMessageDialog(this, "Password baru minimal 8 karakter.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int xp;
        try {
            xp = Integer.parseInt(xpField.getText().trim());
            if (xp < 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "XP harus berupa angka >= 0.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            if (userDAO.emailExists(email, target.getId())) {
                JOptionPane.showMessageDialog(this, "Email sudah dipakai pengguna lain.",
                        "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            target.setName(name);
            target.setEmail(email);
            target.setXp(xp);
            target.setRole((String) roleBox.getSelectedItem());
            userDAO.update(target);
            if (!newPass.isEmpty()) {
                userDAO.updatePassword(target.getId(), newPass);
            }
            if (Session.isLoggedIn() && Session.currentUser.getId() == target.getId()) {
                Session.currentUser.setName(target.getName());
                Session.currentUser.setEmail(target.getEmail());
                Session.currentUser.setXp(target.getXp());
                Session.currentUser.setRole(target.getRole());
            }
            loadData();
        } catch (SQLException e) {
            showError("Gagal memperbarui pengguna", e);
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih pengguna yang ingin dihapus.",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        User target = users.get(row);
        if (Session.isLoggedIn() && Session.currentUser.getId() == target.getId()) {
            JOptionPane.showMessageDialog(this, "Tidak dapat menghapus akun admin yang sedang login.",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Hapus pengguna \"" + target.getName() + "\" (" + target.getEmail() + ")?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            userDAO.delete(target.getId());
            loadData();
        } catch (SQLException e) {
            showError("Gagal menghapus pengguna", e);
        }
    }

    private void showError(String prefix, SQLException e) {
        JOptionPane.showMessageDialog(this, prefix + ":\n" + e.getMessage(),
                "Database Error", JOptionPane.ERROR_MESSAGE);
    }
}
