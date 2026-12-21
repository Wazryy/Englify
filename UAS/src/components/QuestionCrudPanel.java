package components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class QuestionCrudPanel extends JPanel {
    private final LessonDAO lessonDAO = new LessonDAO();
    private final QuestionDAO questionDAO = new QuestionDAO();
    private final JComboBox<Lesson> lessonFilter = new JComboBox<>();
    private final DefaultTableModel model;
    private final JTable table;
    private List<Question> questions = new ArrayList<>();
    private boolean loadingLessons = false;

    public QuestionCrudPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(16, 16, 16, 16));
        setBackground(AppTheme.BG_CANVAS);

        String[] cols = { "ID", "Pertanyaan", "Opsi A", "Opsi B", "Opsi C", "Opsi D", "Benar", "Urutan" };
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

        JLabel filterLabel = new JLabel("Filter Pelajaran:");
        filterLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        filterLabel.setForeground(AppTheme.TEXT_DARK);
        toolbar.add(filterLabel);
        lessonFilter.setPreferredSize(new Dimension(240, 32));
        lessonFilter.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lessonFilter.setBackground(Color.WHITE);
        lessonFilter.setForeground(AppTheme.TEXT_DARK);
        lessonFilter.addActionListener(e -> {
            if (!loadingLessons) {
                loadQuestions();
            }
        });
        toolbar.add(lessonFilter);

        JButton addBtn = AppTheme.createStyledButton("Tambah", AppTheme.PRIMARY, AppTheme.PRIMARY_HOVER, Color.WHITE);
        JButton editBtn = AppTheme.createStyledButton("Edit", AppTheme.SECONDARY, AppTheme.SECONDARY_DARK, Color.WHITE);
        JButton deleteBtn = AppTheme.createStyledButton("Hapus", AppTheme.RED_ERROR, AppTheme.RED_DARK, Color.WHITE);
        JButton refreshBtn = AppTheme.createStyledButton("Refresh", AppTheme.SURFACE_MUTED, AppTheme.BORDER_LIGHT,
                AppTheme.TEXT_DARK);

        addBtn.addActionListener(e -> showForm(null));
        editBtn.addActionListener(e -> editSelected());
        deleteBtn.addActionListener(e -> deleteSelected());
        refreshBtn.addActionListener(e -> loadLessons());

        toolbar.add(addBtn);
        toolbar.add(editBtn);
        toolbar.add(deleteBtn);
        toolbar.add(refreshBtn);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER_LIGHT));
        scroll.getViewport().setBackground(Color.WHITE);

        add(toolbar, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        loadLessons();
    }

    public void loadLessons() {
        Lesson prev = (Lesson) lessonFilter.getSelectedItem();
        int prevId = prev != null ? prev.getId() : -1;
        loadingLessons = true;
        try {
            List<Lesson> lessons = lessonDAO.findAll();
            lessonFilter.removeAllItems();
            int restoreIdx = 0;
            for (int i = 0; i < lessons.size(); i++) {
                lessonFilter.addItem(lessons.get(i));
                if (lessons.get(i).getId() == prevId) {
                    restoreIdx = i;
                }
            }
            if (!lessons.isEmpty()) {
                lessonFilter.setSelectedIndex(restoreIdx);
            }
        } catch (SQLException e) {
            showError("Gagal memuat daftar pelajaran", e);
        } finally {
            loadingLessons = false;
        }
        loadQuestions();
    }

    private void loadQuestions() {
        Lesson selected = (Lesson) lessonFilter.getSelectedItem();
        model.setRowCount(0);
        questions = new ArrayList<>();
        if (selected == null) {
            return;
        }
        try {
            questions = questionDAO.findByLesson(selected.getId());
            for (Question q : questions) {
                model.addRow(new Object[] {
                        q.getId(), q.getQuestionText(), q.getOptionA(), q.getOptionB(),
                        q.getOptionC(), q.getOptionD(), q.getCorrectLetter(), q.getOrderIndex()
                });
            }
        } catch (SQLException e) {
            showError("Gagal memuat daftar soal", e);
        }
    }

    private void editSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih soal yang ingin diedit.",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        showForm(questions.get(row));
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih soal yang ingin dihapus.",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Question target = questions.get(row);
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Hapus soal ID " + target.getId() + "?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            questionDAO.delete(target.getId());
            loadQuestions();
        } catch (SQLException e) {
            showError("Gagal menghapus soal", e);
        }
    }

    private void showForm(Question existing) {
        Lesson selectedLesson = (Lesson) lessonFilter.getSelectedItem();
        if (selectedLesson == null) {
            JOptionPane.showMessageDialog(this, "Tambahkan pelajaran terlebih dahulu.",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JTextField qField = new JTextField(existing != null ? existing.getQuestionText() : "", 30);
        JTextField aField = new JTextField(existing != null ? existing.getOptionA() : "");
        JTextField bField = new JTextField(existing != null ? existing.getOptionB() : "");
        JTextField cField = new JTextField(existing != null ? existing.getOptionC() : "");
        JTextField dField = new JTextField(existing != null ? existing.getOptionD() : "");
        JComboBox<String> correctBox = new JComboBox<>(new String[] { "A (0)", "B (1)", "C (2)", "D (3)" });
        correctBox.setSelectedIndex(existing != null ? existing.getCorrectOption() : 0);
        JTextField orderField = new JTextField(
                String.valueOf(existing != null ? existing.getOrderIndex() : questions.size()));

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Pelajaran:"));
        form.add(new JLabel(selectedLesson.toString()));
        form.add(new JLabel("Pertanyaan:"));
        form.add(qField);
        form.add(new JLabel("Opsi A:"));
        form.add(aField);
        form.add(new JLabel("Opsi B:"));
        form.add(bField);
        form.add(new JLabel("Opsi C:"));
        form.add(cField);
        form.add(new JLabel("Opsi D:"));
        form.add(dField);
        form.add(new JLabel("Jawaban Benar:"));
        form.add(correctBox);
        form.add(new JLabel("Urutan (order_index):"));
        form.add(orderField);

        int res = JOptionPane.showConfirmDialog(
                this, form, existing == null ? "Tambah Soal" : "Edit Soal",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) {
            return;
        }

        String qText = qField.getText().trim();
        String opA = aField.getText().trim();
        String opB = bField.getText().trim();
        String opC = cField.getText().trim();
        String opD = dField.getText().trim();
        if (qText.isEmpty() || opA.isEmpty() || opB.isEmpty() || opC.isEmpty() || opD.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pertanyaan dan semua opsi wajib diisi.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int orderIndex;
        try {
            orderIndex = Integer.parseInt(orderField.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Urutan harus berupa angka.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int correct = correctBox.getSelectedIndex();
        try {
            if (existing == null) {
                questionDAO.create(new Question(0, selectedLesson.getId(), qText, opA, opB, opC, opD, correct, orderIndex));
            } else {
                existing.setLessonId(selectedLesson.getId());
                existing.setQuestionText(qText);
                existing.setOptionA(opA);
                existing.setOptionB(opB);
                existing.setOptionC(opC);
                existing.setOptionD(opD);
                existing.setCorrectOption(correct);
                existing.setOrderIndex(orderIndex);
                questionDAO.update(existing);
            }
            loadQuestions();
        } catch (SQLException e) {
            showError("Gagal menyimpan soal", e);
        }
    }

    private void showError(String prefix, SQLException e) {
        JOptionPane.showMessageDialog(this, prefix + ":\n" + e.getMessage(),
                "Database Error", JOptionPane.ERROR_MESSAGE);
    }
}
