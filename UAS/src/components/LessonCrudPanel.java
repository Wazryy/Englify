package components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LessonCrudPanel extends JPanel {
    private final LessonDAO lessonDAO = new LessonDAO();
    private final DefaultTableModel model;
    private final JTable table;
    private List<Lesson> lessons = new ArrayList<>();

    public LessonCrudPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(16, 16, 16, 16));
        setBackground(AppTheme.BG_CANVAS);

        String[] cols = { "ID", "Unit ID", "Judul", "Deskripsi", "XP Reward", "Urutan" };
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

        JButton addBtn = AppTheme.createStyledButton("Tambah", AppTheme.PRIMARY, AppTheme.PRIMARY_HOVER, Color.WHITE);
        JButton editBtn = AppTheme.createStyledButton("Edit", AppTheme.SECONDARY, AppTheme.SECONDARY_DARK, Color.WHITE);
        JButton deleteBtn = AppTheme.createStyledButton("Hapus", AppTheme.RED_ERROR, AppTheme.RED_DARK, Color.WHITE);
        JButton refreshBtn = AppTheme.createStyledButton("Refresh", AppTheme.SURFACE_MUTED, AppTheme.BORDER_LIGHT,
                AppTheme.TEXT_DARK);

        addBtn.addActionListener(e -> showForm(null));
        editBtn.addActionListener(e -> editSelected());
        deleteBtn.addActionListener(e -> deleteSelected());
        refreshBtn.addActionListener(e -> loadData());

        toolbar.add(addBtn);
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
            lessons = lessonDAO.findAll();
            model.setRowCount(0);
            for (Lesson l : lessons) {
                model.addRow(new Object[] {
                        l.getId(), l.getUnitId(), l.getTitle(), l.getDescription(),
                        l.getXpReward(), l.getOrderIndex()
                });
            }
        } catch (SQLException e) {
            showError("Gagal memuat data pelajaran", e);
        }
    }

    private void editSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih pelajaran yang ingin diedit.",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        showForm(lessons.get(row));
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih pelajaran yang ingin dihapus.",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Lesson target = lessons.get(row);
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Hapus pelajaran \"" + target.getTitle() + "\" beserta semua soal dan progres terkait?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            lessonDAO.delete(target.getId());
            loadData();
        } catch (SQLException e) {
            showError("Gagal menghapus pelajaran", e);
        }
    }

    private void showForm(Lesson existing) {
        int defaultUnitId = 1;
        if (existing == null) {
            try {
                defaultUnitId = lessonDAO.getDefaultUnitId();
            } catch (SQLException e) {
                showError("Gagal mengambil unit default", e);
                return;
            }
        }

        JTextField unitIdField = new JTextField(String.valueOf(existing != null ? existing.getUnitId() : defaultUnitId));
        JTextField titleField = new JTextField(existing != null ? existing.getTitle() : "");
        JTextField descField = new JTextField(existing != null ? existing.getDescription() : "");
        JTextField xpField = new JTextField(String.valueOf(existing != null ? existing.getXpReward() : 25));
        JTextField orderField = new JTextField(String.valueOf(existing != null ? existing.getOrderIndex() : lessons.size()));

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Unit ID:"));
        form.add(unitIdField);
        form.add(new JLabel("Judul:"));
        form.add(titleField);
        form.add(new JLabel("Deskripsi:"));
        form.add(descField);
        form.add(new JLabel("XP Reward:"));
        form.add(xpField);
        form.add(new JLabel("Urutan (order_index):"));
        form.add(orderField);

        int res = JOptionPane.showConfirmDialog(
                this, form, existing == null ? "Tambah Pelajaran" : "Edit Pelajaran",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) {
            return;
        }

        String title = titleField.getText().trim();
        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Judul pelajaran tidak boleh kosong.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int unitId;
        int xpReward;
        int orderIndex;
        try {
            unitId = Integer.parseInt(unitIdField.getText().trim());
            xpReward = Integer.parseInt(xpField.getText().trim());
            orderIndex = Integer.parseInt(orderField.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Unit ID, XP Reward, dan Urutan harus berupa angka.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            if (existing == null) {
                lessonDAO.create(new Lesson(0, unitId, title, descField.getText().trim(), xpReward, orderIndex));
            } else {
                existing.setUnitId(unitId);
                existing.setTitle(title);
                existing.setDescription(descField.getText().trim());
                existing.setXpReward(xpReward);
                existing.setOrderIndex(orderIndex);
                lessonDAO.update(existing);
            }
            loadData();
        } catch (SQLException e) {
            showError("Gagal menyimpan pelajaran", e);
        }
    }

    private void showError(String prefix, SQLException e) {
        JOptionPane.showMessageDialog(this, prefix + ":\n" + e.getMessage(),
                "Database Error", JOptionPane.ERROR_MESSAGE);
    }
}
