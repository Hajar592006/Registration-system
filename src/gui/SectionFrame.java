package gui;

import manager.CourseManager;
import manager.RegistrationManager;
import manager.SectionManager;
import model.Course;
import model.Lecturer;
import model.Section;
import service.UserFileManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

public class SectionFrame extends JFrame {

    private final SectionManager sectionManager;
    private final CourseManager courseManager;
    private final List<Lecturer> lecturers;
    private final RegistrationManager registrationManager; // optional (capacity check)

    private JTextField txtId;
    private JComboBox<String> cmbCourse;
    private JComboBox<String> cmbLecturer;
    private JTextField txtCapacity;
    private JComboBox<DayOfWeek> cmbDay;
    private JTextField txtStart;
    private JTextField txtEnd;

    private JTable table;
    private DefaultTableModel tableModel;

    private String selectedId;
    private boolean filtered = false;

    /** Standalone constructor (creates its own SectionManager). Prefer the shared one. */
    public SectionFrame(CourseManager courseManager, List<Lecturer> lecturers) {
        this(new SectionManager(courseManager, lecturers), courseManager, lecturers, null);
    }

    /** Uses the SectionManager shared by the whole application. */
    public SectionFrame(SectionManager sectionManager,
                        CourseManager courseManager,
                        List<Lecturer> lecturers,
                        RegistrationManager registrationManager) {

        this.sectionManager = sectionManager;
        this.courseManager = courseManager;
        this.lecturers = lecturers;
        this.registrationManager = registrationManager;

        Theme.install();

        setTitle("Section Management");
        setSize(980, 680);
        setMinimumSize(new Dimension(900, 620));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BACKGROUND);
        root.add(Theme.headerBar("Section Management",
                "Create sections, assign lecturers and set capacity"), BorderLayout.NORTH);
        root.add(buildBody(), BorderLayout.CENTER);
        setContentPane(root);

        Theme.refreshOnFocus(this, () -> {
            reloadChoices();
            if (!filtered) {
                refreshTable(sectionManager.getAllSections());
            }
        });
        reloadChoices();
        refreshTable(sectionManager.getAllSections());
    }

    private JPanel buildBody() {

        JPanel body = Theme.body(new BorderLayout(0, 14));

        // ----- Form -----
        txtId = Theme.textField(10);
        cmbCourse = Theme.comboBox(new String[0]);
        cmbLecturer = Theme.comboBox(new String[0]);
        txtCapacity = Theme.textField(6);
        cmbDay = Theme.comboBox(DayOfWeek.values());
        txtStart = Theme.textField(8);
        txtEnd = Theme.textField(8);
        txtStart.setToolTipText("HH:mm");
        txtEnd.setToolTipText("HH:mm");

        JPanel form = Theme.card(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(4, 6, 4, 6);
        c.weightx = 1;

        c.gridy = 0;
        c.gridx = 0; form.add(labeled("Section ID", txtId), c);
        c.gridx = 1; form.add(labeled("Course", cmbCourse), c);
        c.gridx = 2; form.add(labeled("Lecturer", cmbLecturer), c);

        c.gridy = 1;
        c.gridx = 0; form.add(labeled("Capacity", txtCapacity), c);
        c.gridx = 1; form.add(labeled("Day", cmbDay), c);

        JPanel times = new JPanel(new GridLayout(1, 2, 10, 0));
        times.setOpaque(false);
        times.add(labeled("Start (HH:mm)", txtStart));
        times.add(labeled("End (HH:mm)", txtEnd));
        c.gridx = 2; form.add(times, c);

        // ----- Table -----
        tableModel = new DefaultTableModel(new String[]{
                "Section ID", "Course", "Lecturer", "Capacity",
                "Enrolled", "Day", "Start", "End"}, 0) {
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
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                selectedId = tableModel.getValueAt(table.getSelectedRow(), 0).toString();
                fillFields(sectionManager.findSectionById(selectedId));
            }
        });

        // ----- Buttons -----
        Theme.RoundedButton add = Theme.primary("Add");
        Theme.RoundedButton update = Theme.primary("Update");
        Theme.RoundedButton delete = Theme.danger("Delete");
        Theme.RoundedButton find = Theme.primary("Find ID");
        Theme.RoundedButton showAll = Theme.secondary("Show All");
        Theme.RoundedButton clear = Theme.secondary("Clear");

        add.addActionListener(e -> addSection());
        update.addActionListener(e -> updateSection());
        delete.addActionListener(e -> deleteSection());
        find.addActionListener(e -> findSection());
        showAll.addActionListener(e -> showAll());
        clear.addActionListener(e -> clearFields());

        JPanel buttons = Theme.row(false, add, update, delete, find, showAll, clear);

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

    // ===== Course / lecturer choices =====

    private void reloadChoices() {
        Object oldCourse = cmbCourse.getSelectedItem();
        Object oldLecturer = cmbLecturer.getSelectedItem();

        cmbCourse.removeAllItems();
        for (Course c : courseManager.getAllCourses()) {
            cmbCourse.addItem(c.getCode() + " - " + c.getTitle());
        }

        cmbLecturer.removeAllItems();
        for (Lecturer l : lecturers) {
            cmbLecturer.addItem(l.getUserId() + " - " + l.getName());
        }

        if (oldCourse != null) {
            cmbCourse.setSelectedItem(oldCourse);
        }
        if (oldLecturer != null) {
            cmbLecturer.setSelectedItem(oldLecturer);
        }
    }

    private static String codeOf(Object item) {
        return item == null ? "" : item.toString().split(" - ", 2)[0];
    }

    // ===== Actions =====

    /** Reads and validates the form. Returns null (after showing a message) when invalid. */
    private Section readForm(String forcedId) {
        try {
            String id = forcedId != null ? forcedId : txtId.getText().trim();

            if (id.isEmpty()) {
                Dialogs.error(this, "Please enter a section ID.");
                return null;
            }
            if (id.contains("|")) {
                Dialogs.error(this, "The character | is not allowed.");
                return null;
            }

            Course course = courseManager.findByCode(codeOf(cmbCourse.getSelectedItem()));
            Lecturer lecturer = findLecturer(codeOf(cmbLecturer.getSelectedItem()));

            if (course == null || lecturer == null) {
                Dialogs.error(this, "Please choose a course and a lecturer.\n"
                        + "(Add them first from Course / User Management if the lists are empty.)");
                return null;
            }

            int capacity = Integer.parseInt(txtCapacity.getText().trim());
            if (capacity <= 0) {
                Dialogs.error(this, "Capacity must be greater than 0.");
                return null;
            }

            LocalTime start = LocalTime.parse(txtStart.getText().trim());
            LocalTime end = LocalTime.parse(txtEnd.getText().trim());

            if (!end.isAfter(start)) {
                Dialogs.error(this, "End time must be after start time.");
                return null;
            }

            return new Section(id, course, lecturer, capacity,
                    (DayOfWeek) cmbDay.getSelectedItem(), start, end);

        } catch (NumberFormatException ex) {
            Dialogs.error(this, "Capacity must be a whole number.");
        } catch (Exception ex) {
            Dialogs.error(this, "Time must be written as HH:mm (for example 09:30).");
        }
        return null;
    }

    private Lecturer findLecturer(String id) {
        for (Lecturer l : lecturers) {
            if (l.getUserId().equals(id)) {
                return l;
            }
        }
        return null;
    }

    private void addSection() {
        Section section = readForm(null);
        if (section == null) {
            return;
        }

        if (sectionManager.addSection(section)) {
            clearFields();
            Dialogs.success(this, "Section added successfully.");
        } else {
            Dialogs.error(this, "Section ID already exists.");
        }
    }

    /**
     * The existing Section object is edited in place (not replaced) so that the
     * registrations, student and lecturer screens keep pointing to the same,
     * up to date object. The section ID itself can not be changed.
     */
    private void updateSection() {
        if (selectedId == null) {
            Dialogs.error(this, "Select a section from the table first.");
            return;
        }

        Section existing = sectionManager.findSectionById(selectedId);
        if (existing == null) {
            Dialogs.error(this, "Section not found.");
            return;
        }

        Section edited = readForm(selectedId);
        if (edited == null) {
            return;
        }

        if (registrationManager != null
                && edited.getCapacity() < registrationManager.getRegisteredStudentCount(existing)) {
            Dialogs.error(this, "Capacity can not be lower than the "
                    + registrationManager.getRegisteredStudentCount(existing)
                    + " students already registered.");
            return;
        }

        existing.setCourse(edited.getCourse());
        existing.setLecturer(edited.getLecturer());
        existing.setCapacity(edited.getCapacity());
        existing.setDay(edited.getDay());
        existing.setStartTime(edited.getStartTime());
        existing.setEndTime(edited.getEndTime());
        sectionManager.saveToFile();

        clearFields();
        Dialogs.success(this, "Section updated successfully.");
    }

    private void deleteSection() {
        String id = selectedId != null ? selectedId : txtId.getText().trim();

        if (id.isEmpty()) {
            Dialogs.error(this, "Select a section from the table first.");
            return;
        }

        Section section = sectionManager.findSectionById(id);
        if (section == null) {
            Dialogs.error(this, "Section not found.");
            return;
        }

        if (registrationManager != null
                && registrationManager.getRegisteredStudentCount(section) > 0) {
            Dialogs.error(this, "Section " + id + " still has registered students. "
                    + "Drop them first.");
            return;
        }

        if (!Dialogs.confirm(this, "Confirm Delete", "Delete section " + id + "?")) {
            return;
        }

        if (sectionManager.deleteSection(id)) {
            clearFields();
            Dialogs.success(this, "Section deleted successfully.");
        } else {
            Dialogs.error(this, "Section not found.");
        }
    }

    private void findSection() {
        Section section = sectionManager.findSectionById(txtId.getText().trim());

        if (section == null) {
            Dialogs.error(this, "Section not found.");
            return;
        }

        filtered = true;
        selectedId = section.getSectionId();
        refreshTable(List.of(section));
        table.setRowSelectionInterval(0, 0);
    }

    private void showAll() {
        filtered = false;
        refreshTable(sectionManager.getAllSections());
    }

    private void fillFields(Section s) {
        if (s == null) {
            return;
        }

        txtId.setText(s.getSectionId());
        txtId.setEditable(false);
        if (s.getCourse() != null) {
            selectItem(cmbCourse, s.getCourse().getCode());
        }
        if (s.getLecturer() != null) {
            selectItem(cmbLecturer, s.getLecturer().getUserId());
        }
        txtCapacity.setText(String.valueOf(s.getCapacity()));
        cmbDay.setSelectedItem(s.getDay());
        txtStart.setText(String.valueOf(s.getStartTime()));
        txtEnd.setText(String.valueOf(s.getEndTime()));
    }

    private void selectItem(JComboBox<String> box, String code) {
        for (int i = 0; i < box.getItemCount(); i++) {
            if (codeOf(box.getItemAt(i)).equals(code)) {
                box.setSelectedIndex(i);
                return;
            }
        }
    }

    private void refreshTable(List<Section> sections) {
        tableModel.setRowCount(0);

        for (Section s : sections) {
            int enrolled = registrationManager == null
                    ? 0 : registrationManager.getRegisteredStudentCount(s);

            tableModel.addRow(new Object[]{
                    s.getSectionId(),
                    s.getCourse() == null ? "-" : s.getCourse().getCode(),
                    s.getLecturer() == null ? "-" : s.getLecturer().getName(),
                    s.getCapacity(),
                    registrationManager == null ? "-" : String.valueOf(enrolled),
                    s.getDay(),
                    s.getStartTime(),
                    s.getEndTime()
            });
        }
    }

    private void clearFields() {
        selectedId = null;
        filtered = false;
        txtId.setText("");
        txtId.setEditable(true);
        txtCapacity.setText("");
        txtStart.setText("");
        txtEnd.setText("");
        cmbDay.setSelectedIndex(0);
        if (cmbCourse.getItemCount() > 0) {
            cmbCourse.setSelectedIndex(0);
        }
        if (cmbLecturer.getItemCount() > 0) {
            cmbLecturer.setSelectedIndex(0);
        }
        refreshTable(sectionManager.getAllSections());
        table.clearSelection();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            CourseManager cm = new CourseManager();
            List<Lecturer> lecturers = new UserFileManager().loadLecturers();
            new SectionFrame(cm, lecturers).setVisible(true);
        });
    }
}
