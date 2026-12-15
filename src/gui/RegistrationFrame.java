package gui;

import manager.RegistrationManager;
import manager.SectionManager;
import manager.StudentManager;

import model.Course;
import model.Registration;
import model.Section;
import model.Student;

import enums.RegistrationStatus;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class RegistrationFrame extends JFrame {

    private final RegistrationManager registrationManager;
    private final StudentManager studentManager;
    private final SectionManager sectionManager;

    private JTextField studentIdField;
    private JTextField sectionIdField;
    private JTextField searchField;
    private JLabel studentInfo;

    private JTable sectionTable;
    private JTable registrationTable;
    private DefaultTableModel sectionModel;
    private DefaultTableModel registrationModel;

    public RegistrationFrame(RegistrationManager registrationManager,
                             StudentManager studentManager,
                             SectionManager sectionManager) {

        this.registrationManager = registrationManager;
        this.studentManager = studentManager;
        this.sectionManager = sectionManager;

        Theme.install();

        setTitle("Course Registration");
        setSize(1060, 720);
        setMinimumSize(new Dimension(940, 640));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BACKGROUND);
        root.add(Theme.headerBar("Course Registration",
                "Search and manage student registrations"), BorderLayout.NORTH);
        root.add(buildBody(), BorderLayout.CENTER);
        setContentPane(root);

        Theme.refreshOnFocus(this, () -> {
            loadSections();
            refreshRegistrations(false);
        });
        loadSections();
    }

    private JPanel buildBody() {

        JPanel body = Theme.body(new BorderLayout(0, 14));

        // ----- Top: student / section inputs + search -----
        studentIdField = Theme.textField(10);
        sectionIdField = Theme.textField(10);
        searchField = Theme.textField(16);

        studentInfo = new JLabel(" ");
        studentInfo.setFont(Theme.FONT_SMALL_BOLD);
        studentInfo.setForeground(Theme.TEXT_SECONDARY);

        Theme.RoundedButton search = Theme.primary("Search");
        Theme.RoundedButton showAll = Theme.secondary("Show All");

        JPanel top = Theme.card(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(2, 6, 2, 6);
        c.gridy = 0;

        c.gridx = 0; c.weightx = 0.2; top.add(labeled("Student ID", studentIdField), c);
        c.gridx = 1; c.weightx = 0.2; top.add(labeled("Section ID", sectionIdField), c);
        c.gridx = 2; c.weightx = 0.4; top.add(labeled("Search Course (code or name)", searchField), c);

        JPanel searchButtons = Theme.row(false, search, showAll);
        c.gridx = 3; c.weightx = 0.2; c.anchor = GridBagConstraints.SOUTH;
        top.add(searchButtons, c);

        c.gridy = 1; c.gridx = 0; c.gridwidth = 4; c.weightx = 1;
        top.add(studentInfo, c);

        // ----- Tables -----
        sectionModel = readOnlyModel("Section ID", "Course", "Lecturer", "Day",
                "Time", "Enrolled / Capacity");
        sectionTable = new JTable(sectionModel);
        Theme.styleTable(sectionTable);

        registrationModel = readOnlyModel("Registration ID", "Student ID", "Course",
                "Section ID", "Semester", "Status");
        registrationTable = new JTable(registrationModel);
        Theme.styleTable(registrationTable);

        JPanel sectionsCard = titledCard("Available Sections", Theme.scroll(sectionTable));
        JPanel registrationsCard = titledCard("Student Registrations",
                Theme.scroll(registrationTable));

        JPanel tables = new JPanel(new GridLayout(2, 1, 0, 12));
        tables.setOpaque(false);
        tables.add(sectionsCard);
        tables.add(registrationsCard);

        // ----- Bottom buttons -----
        Theme.RoundedButton register = Theme.primary("Register");
        Theme.RoundedButton drop = Theme.danger("Drop Section");
        Theme.RoundedButton refresh = Theme.secondary("Refresh");

        JPanel buttons = Theme.row(true, register, drop, refresh);

        // ----- Actions -----
        search.addActionListener(e -> searchCourse());
        searchField.addActionListener(e -> searchCourse());
        showAll.addActionListener(e -> {
            searchField.setText("");
            loadSections();
        });
        register.addActionListener(e -> registerStudent());
        drop.addActionListener(e -> dropSection());
        refresh.addActionListener(e -> {
            loadSections();
            refreshRegistrations(true);
        });
        studentIdField.addActionListener(e -> refreshRegistrations(true));

        sectionTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && sectionTable.getSelectedRow() != -1) {
                sectionIdField.setText(sectionModel
                        .getValueAt(sectionTable.getSelectedRow(), 0).toString());
            }
        });
        registrationTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && registrationTable.getSelectedRow() != -1) {
                sectionIdField.setText(registrationModel
                        .getValueAt(registrationTable.getSelectedRow(), 3).toString());
            }
        });

        body.add(top, BorderLayout.NORTH);
        body.add(tables, BorderLayout.CENTER);
        body.add(buttons, BorderLayout.SOUTH);
        return body;
    }

    private DefaultTableModel readOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JPanel labeled(String text, JComponent field) {
        JPanel p = new JPanel(new BorderLayout(0, 5));
        p.setOpaque(false);
        p.add(Theme.label(text), BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    private JPanel titledCard(String title, JComponent content) {
        JPanel card = Theme.card(new BorderLayout(0, 10));
        JLabel l = new JLabel(title);
        l.setFont(new Font("Arial", Font.BOLD, 16));
        l.setForeground(Theme.TEXT);
        card.add(l, BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    // ===== Sections =====

    /** Fills the sections table, using the search text as a filter (if any). */
    private void loadSections() {

        String filter = searchField.getText().trim().toLowerCase();
        int selected = sectionTable.getSelectedRow();
        sectionModel.setRowCount(0);

        for (Section section : sectionManager.getAllSections()) {

            Course course = section.getCourse();

            if (!filter.isEmpty()) {
                if (course == null
                        || !(course.getCode().toLowerCase().contains(filter)
                        || course.getTitle().toLowerCase().contains(filter))) {
                    continue;
                }
            }

            sectionModel.addRow(new Object[]{
                    section.getSectionId(),
                    UiUtil.courseText(section),
                    UiUtil.lecturerText(section),
                    UiUtil.dayText(section.getDay()),
                    UiUtil.timeText(section),
                    registrationManager.getRegisteredStudentCount(section)
                            + " / " + section.getCapacity()
            });
        }

        if (selected >= 0 && selected < sectionModel.getRowCount()) {
            sectionTable.setRowSelectionInterval(selected, selected);
        }
    }

    private void searchCourse() {
        if (searchField.getText().trim().isEmpty()) {
            Dialogs.error(this, "Enter a course name or code.");
            return;
        }

        loadSections();

        if (sectionModel.getRowCount() == 0) {
            Dialogs.info(this, "No courses found.");
        }
    }

    // ===== Register / drop =====

    private Student readStudent() {
        String id = studentIdField.getText().trim();
        if (id.isEmpty()) {
            Dialogs.error(this, "Enter the Student ID.");
            return null;
        }
        Student student = studentManager.findStudentById(id);
        if (student == null) {
            Dialogs.error(this, "Student not found.");
        }
        return student;
    }

    private Section readSection() {
        String id = sectionIdField.getText().trim();
        if (id.isEmpty()) {
            Dialogs.error(this, "Enter or select a Section ID.");
            return null;
        }
        Section section = sectionManager.findSectionById(id);
        if (section == null) {
            Dialogs.error(this, "Section not found.");
        }
        return section;
    }

    private void registerStudent() {

        Student student = readStudent();
        if (student == null) {
            return;
        }
        Section section = readSection();
        if (section == null) {
            return;
        }

        if (registrationManager.registerStudent(student, section)) {
            loadSections();
            refreshRegistrations(false);
            Dialogs.success(this, "Registration successful!");
        } else {
            Dialogs.error(this, UiUtil.explainRegistrationFailure(
                    registrationManager, student, section));
        }
    }

    private void dropSection() {

        Student student = readStudent();
        if (student == null) {
            return;
        }
        Section section = readSection();
        if (section == null) {
            return;
        }

        if (!registrationManager.isStudentRegistered(student, section)) {
            Dialogs.error(this, "This student is not registered in this section.");
            return;
        }

        if (!Dialogs.confirm(this, "Confirm Drop", "Drop student " + student.getUserId()
                + " from section " + section.getSectionId() + "?")) {
            return;
        }

        if (registrationManager.dropSection(student, section)) {
            loadSections();
            refreshRegistrations(false);
            Dialogs.success(this, "Section dropped successfully!");
        } else {
            Dialogs.error(this, "Registration not found.");
        }
    }

    // ===== Student registrations =====

    private void refreshRegistrations(boolean complain) {

        registrationModel.setRowCount(0);
        String id = studentIdField.getText().trim();

        if (id.isEmpty()) {
            studentInfo.setText(" ");
            if (complain) {
                Dialogs.error(this, "Enter the Student ID.");
            }
            return;
        }

        Student student = studentManager.findStudentById(id);

        if (student == null) {
            studentInfo.setText("No student with this ID.");
            studentInfo.setForeground(Theme.DANGER);
            if (complain) {
                Dialogs.error(this, "Student not found.");
            }
            return;
        }

        studentInfo.setText(student.getName() + "  |  " + student.getMajor());
        studentInfo.setForeground(Theme.TEXT_SECONDARY);

        for (Registration r : registrationManager.getAllRegistrations()) {

            if (r == null || r.getStudent() == null || r.getSection() == null
                    || r.getStatus() != RegistrationStatus.REGISTERED
                    || !r.getStudent().getUserId().equals(student.getUserId())) {
                continue;
            }

            registrationModel.addRow(new Object[]{
                    r.getRegistrationId(),
                    r.getStudent().getUserId(),
                    UiUtil.courseText(r.getSection()),
                    r.getSection().getSectionId(),
                    r.getSemester(),
                    r.getStatus()
            });
        }
    }
}
