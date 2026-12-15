package gui;

import manager.CourseManager;
import manager.SectionManager;
import model.Course;
import model.Section;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CourseFrame extends JFrame {

    private final CourseManager courseManager;
    private final SectionManager sectionManager; // optional: protects courses that are in use

    private JTextField txtCode;
    private JTextField txtTitle;
    private JTextField txtCreditHours;
    private JTable table;
    private DefaultTableModel tableModel;

    /** true while the table shows a search result instead of all courses */
    private boolean filtered = false;

    public CourseFrame(CourseManager courseManager) {
        this(courseManager, null);
    }

    public CourseFrame(CourseManager courseManager, SectionManager sectionManager) {
        this.courseManager = courseManager;
        this.sectionManager = sectionManager;

        Theme.install();

        setTitle("Course Management");
        setSize(860, 600);
        setMinimumSize(new Dimension(760, 520));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BACKGROUND);
        root.add(Theme.headerBar("Course Management",
                "Add, update, delete and search courses"), BorderLayout.NORTH);
        root.add(buildBody(), BorderLayout.CENTER);
        setContentPane(root);

        Theme.refreshOnFocus(this, () -> {
            if (!filtered) {
                refreshTable(courseManager.getAllCourses());
            }
        });
        refreshTable(courseManager.getAllCourses());
    }

    private JPanel buildBody() {

        JPanel body = Theme.body(new BorderLayout(0, 14));

        // ----- Form -----
        txtCode = Theme.textField(12);
        txtTitle = Theme.textField(20);
        txtCreditHours = Theme.textField(6);

        JPanel form = Theme.card(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 6, 0, 6);
        c.gridy = 0;

        c.gridx = 0; c.weightx = 0.25; form.add(labeled("Course Code", txtCode), c);
        c.gridx = 1; c.weightx = 0.55; form.add(labeled("Course Title", txtTitle), c);
        c.gridx = 2; c.weightx = 0.20; form.add(labeled("Credit Hours", txtCreditHours), c);

        // ----- Table -----
        tableModel = new DefaultTableModel(
                new String[]{"Code", "Title", "Credit Hours"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        Theme.styleTable(table);

        JPanel tableCard = Theme.card(new BorderLayout());
        tableCard.add(Theme.scroll(table), BorderLayout.CENTER);

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (!e.getValueIsAdjusting() && row != -1) {
                txtCode.setText(tableModel.getValueAt(row, 0).toString());
                txtTitle.setText(tableModel.getValueAt(row, 1).toString());
                txtCreditHours.setText(tableModel.getValueAt(row, 2).toString());
            }
        });

        // ----- Buttons -----
        Theme.RoundedButton add = Theme.primary("Add");
        Theme.RoundedButton update = Theme.primary("Update");
        Theme.RoundedButton delete = Theme.danger("Delete");
        Theme.RoundedButton findCode = Theme.primary("Find Code");
        Theme.RoundedButton searchTitle = Theme.primary("Search Title");
        Theme.RoundedButton showAll = Theme.secondary("Show All");
        Theme.RoundedButton clear = Theme.secondary("Clear");

        add.addActionListener(e -> addCourse());
        update.addActionListener(e -> updateCourse());
        delete.addActionListener(e -> deleteCourse());
        findCode.addActionListener(e -> findByCode());
        searchTitle.addActionListener(e -> searchByTitle());
        showAll.addActionListener(e -> showAll());
        clear.addActionListener(e -> clearFields());

        JPanel buttons = Theme.row(false, add, update, delete, findCode,
                searchTitle, showAll, clear);

        body.add(form, BorderLayout.NORTH);
        body.add(tableCard, BorderLayout.CENTER);
        body.add(buttons, BorderLayout.SOUTH);
        return body;
    }

    private JPanel labeled(String text, JComponent field) {
        JPanel p = new JPanel(new BorderLayout(0, 5));
        p.setOpaque(false);
        p.add(Theme.label(text), BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    // ===== Actions =====

    private void addCourse() {
        String code = txtCode.getText().trim();
        String title = txtTitle.getText().trim();

        if (code.isEmpty() || title.isEmpty()) {
            Dialogs.error(this, "Please enter both code and title.");
            return;
        }
        if (hasPipe(code, title)) {
            return;
        }
        Integer hours = parseHours();
        if (hours == null) {
            return;
        }

        if (courseManager.addCourse(new Course(code, title, hours))) {
            clearFields();
            Dialogs.success(this, "Course added successfully.");
        } else {
            Dialogs.error(this, "Course code already exists.");
        }
    }

    private void updateCourse() {
        String code = txtCode.getText().trim();
        String title = txtTitle.getText().trim();

        if (code.isEmpty()) {
            Dialogs.error(this, "Please enter or select a course code to update.");
            return;
        }
        if (hasPipe(title)) {
            return;
        }
        Integer hours = parseHours();
        if (hours == null) {
            return;
        }

        if (courseManager.updateCourse(code, title, hours)) {
            clearFields();
            Dialogs.success(this, "Course updated successfully.");
        } else {
            Dialogs.error(this, "Course not found.");
        }
    }

    private void deleteCourse() {
        String code = txtCode.getText().trim();

        if (code.isEmpty()) {
            Dialogs.error(this, "Please enter or select a course code to delete.");
            return;
        }
        if (courseManager.findByCode(code) == null) {
            Dialogs.error(this, "Course not found.");
            return;
        }

        // Sections that point to a deleted course would be lost at the next reload.
        if (sectionManager != null) {
            for (Section s : sectionManager.getAllSections()) {
                if (s.getCourse() != null
                        && s.getCourse().getCode().equalsIgnoreCase(code)) {
                    Dialogs.error(this, "This course is used by section "
                            + s.getSectionId() + ". Delete or change that section first.");
                    return;
                }
            }
        }

        if (!Dialogs.confirm(this, "Confirm Delete",
                "Delete course " + code + "?")) {
            return;
        }

        if (courseManager.deleteCourse(code)) {
            clearFields();
            Dialogs.success(this, "Course deleted.");
        } else {
            Dialogs.error(this, "Course not found.");
        }
    }

    private void findByCode() {
        String code = txtCode.getText().trim();

        if (code.isEmpty()) {
            Dialogs.error(this, "Please enter a course code.");
            return;
        }

        Course c = courseManager.findByCode(code);
        if (c == null) {
            Dialogs.error(this, "Course not found.");
            return;
        }

        filtered = true;
        refreshTable(List.of(c));
        table.setRowSelectionInterval(0, 0);
    }

    private void searchByTitle() {
        String title = txtTitle.getText().trim();

        if (title.isEmpty()) {
            Dialogs.error(this, "Please enter a title keyword to search.");
            return;
        }

        List<Course> matches = courseManager.searchByTitle(title);
        if (matches.isEmpty()) {
            Dialogs.info(this, "No matching courses found.");
            return;
        }

        filtered = true;
        refreshTable(matches);
    }

    private void showAll() {
        filtered = false;
        refreshTable(courseManager.getAllCourses());
    }

    private Integer parseHours() {
        try {
            int h = Integer.parseInt(txtCreditHours.getText().trim());
            if (h <= 0) {
                Dialogs.error(this, "Credit hours must be greater than 0.");
                return null;
            }
            return h;
        } catch (NumberFormatException ex) {
            Dialogs.error(this, "Credit hours must be a valid integer.");
            return null;
        }
    }

    /** '|' is the separator of Courses.txt, so it can not be part of a value. */
    private boolean hasPipe(String... values) {
        for (String v : values) {
            if (v.contains("|")) {
                Dialogs.error(this, "The character | is not allowed.");
                return true;
            }
        }
        return false;
    }

    private void refreshTable(List<Course> list) {
        tableModel.setRowCount(0);
        for (Course c : list) {
            tableModel.addRow(new Object[]{c.getCode(), c.getTitle(), c.getCreditHours()});
        }
    }

    private void clearFields() {
        txtCode.setText("");
        txtTitle.setText("");
        txtCreditHours.setText("");
        filtered = false;
        refreshTable(courseManager.getAllCourses());
        table.clearSelection();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CourseFrame(new CourseManager()).setVisible(true));
    }
}
