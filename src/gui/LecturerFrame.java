package gui;

import manager.AuthenticationManager;
import manager.CourseManager;
import manager.RegistrationManager;
import manager.SectionManager;
import manager.StudentManager;
import service.UserFileManager;

import model.Lecturer;
import model.Section;
import model.Student;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/** Lecturer dashboard: assigned sections, schedule and registered students. */
public class LecturerFrame extends JFrame {

    private static final String ALL = "All sections";

    private final AuthenticationManager auth;
    private final Lecturer lecturer;
    private final SectionManager sectionManager;
    private final RegistrationManager registrationManager;
    private final StudentManager studentManager;
    private final UserFileManager userFileManager;
    private final List<Lecturer> lecturers;
    private final CourseManager courseManager;

    private JTable sectionsTable;
    private JTable studentsTable;
    private DefaultTableModel sectionsModel;
    private DefaultTableModel studentsModel;
    private JLabel sectionsCount;
    private JLabel studentsCount;
    private JComboBox<String> sectionFilter;
    private Theme.Tabs tabs;
    private boolean loading = false;

    /** Legacy constructor (no CourseManager) - kept for compatibility. */
    public LecturerFrame(AuthenticationManager auth,
                         Lecturer lecturer,
                         SectionManager sectionManager,
                         RegistrationManager registrationManager,
                         StudentManager studentManager,
                         UserFileManager userFileManager,
                         List<Lecturer> lecturers) {
        this(auth, lecturer, sectionManager, registrationManager, studentManager,
                userFileManager, lecturers, new CourseManager());
    }

    public LecturerFrame(AuthenticationManager auth,
                         Lecturer lecturer,
                         SectionManager sectionManager,
                         RegistrationManager registrationManager,
                         StudentManager studentManager,
                         UserFileManager userFileManager,
                         List<Lecturer> lecturers,
                         CourseManager courseManager) {

        this.auth = auth;
        this.lecturer = lecturer;
        this.sectionManager = sectionManager;
        this.registrationManager = registrationManager;
        this.studentManager = studentManager;
        this.userFileManager = userFileManager;
        this.lecturers = lecturers;
        this.courseManager = courseManager;

        Theme.install();

        setTitle("Lecturer Dashboard");
        setSize(1100, 700);
        setMinimumSize(new Dimension(980, 620));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BACKGROUND);
        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(buildContent(), BorderLayout.CENTER);
        setContentPane(root);

        Theme.refreshOnFocus(this, this::loadData);
        loadData();
    }

    // ===== Sidebar =====

    private JPanel buildSidebar() {

        JPanel sidebar = Theme.sidebar("UNIVERSITY\nREGISTRATION\nSYSTEM", 230);

        Theme.RoundedButton sections = Theme.sidebar("My Sections & Schedule");
        Theme.RoundedButton students = Theme.sidebar("Students");
        Theme.RoundedButton logout = Theme.danger("Logout");
        logout.setAlignmentX(Component.LEFT_ALIGNMENT);
        logout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));

        sections.addActionListener(e -> tabs.select("My Sections & Schedule"));
        students.addActionListener(e -> tabs.select("Students"));
        logout.addActionListener(e -> logout());

        sidebar.add(sections);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(students);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(logout);
        return sidebar;
    }

    private void logout() {
        if (!Dialogs.confirm(this, "Logout", "Are you sure you want to logout?")) {
            return;
        }
        auth.logout();
        dispose();
        LoginFrame.showLogin(auth, studentManager, userFileManager, lecturers,
                sectionManager, registrationManager, courseManager);
    }

    // ===== Content =====

    private JPanel buildContent() {

        JPanel main = new JPanel(new BorderLayout(0, 18));
        main.setBackground(Theme.BACKGROUND);
        main.setBorder(new EmptyBorder(26, 28, 26, 28));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(Theme.heading("Welcome, " + lecturer.getName(),
                "Your sections, schedule and registered students"), BorderLayout.WEST);
        header.add(Theme.centered(Theme.badge(
                String.valueOf(lecturer.getRole()).replace('_', ' '), Theme.PRIMARY)),
                BorderLayout.EAST);

        // Info + stat cards
        sectionsCount = statNumber();
        studentsCount = statNumber();

        JPanel cards = new JPanel(new GridLayout(1, 4, 16, 0));
        cards.setOpaque(false);
        cards.add(infoCard("Department", lecturer.getDepartment(), Theme.ACCENT_BLUE));
        cards.add(infoCard("Academic Title", lecturer.getTitle(), Theme.ACCENT_PURPLE));
        cards.add(statCard("Assigned Sections", sectionsCount, Theme.ACCENT_GREEN));
        cards.add(statCard("Registered Students", studentsCount, Theme.ACCENT_GOLD));

        // Tables
        sectionsModel = readOnlyModel("Section ID", "Course", "Course Code", "Day",
                "Start Time", "End Time", "Capacity", "Enrolled");
        studentsModel = readOnlyModel("Student ID", "Student Name", "Email", "Phone",
                "Section ID");

        sectionsTable = new JTable(sectionsModel);
        studentsTable = new JTable(studentsModel);
        Theme.styleTable(sectionsTable);
        Theme.styleTable(studentsTable);

        sectionFilter = Theme.comboBox(new String[]{ALL});
        sectionFilter.addActionListener(e -> {
            if (!loading) {
                loadStudents();
            }
        });

        JPanel sectionsCard = Theme.card(new BorderLayout());
        sectionsCard.add(Theme.scroll(sectionsTable), BorderLayout.CENTER);

        JPanel filterRow = Theme.row(false, Theme.hint("Show students of:"), sectionFilter);

        JPanel studentsCard = Theme.card(new BorderLayout(0, 12));
        studentsCard.add(filterRow, BorderLayout.NORTH);
        studentsCard.add(Theme.scroll(studentsTable), BorderLayout.CENTER);

        tabs = new Theme.Tabs();
        tabs.addTab("My Sections & Schedule", sectionsCard);
        tabs.addTab("Students", studentsCard);

        JPanel center = new JPanel(new BorderLayout(0, 16));
        center.setOpaque(false);
        center.add(cards, BorderLayout.NORTH);
        center.add(tabs, BorderLayout.CENTER);

        main.add(header, BorderLayout.NORTH);
        main.add(center, BorderLayout.CENTER);
        return main;
    }

    private DefaultTableModel readOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JLabel statNumber() {
        JLabel l = new JLabel("0");
        l.setFont(new Font("Arial", Font.BOLD, 26));
        l.setForeground(Theme.TEXT);
        return l;
    }

    private JPanel infoCard(String heading, String value, Color accent) {
        JLabel data = new JLabel(value == null || value.isBlank() ? "Not specified" : value);
        data.setFont(new Font("Arial", Font.BOLD, 15));
        data.setForeground(Theme.TEXT);
        return card(heading, data, accent);
    }

    private JPanel statCard(String heading, JLabel number, Color accent) {
        return card(heading, number, accent);
    }

    private JPanel card(String heading, JComponent value, Color accent) {
        Theme.RoundedPanel card = new Theme.RoundedPanel(16, Theme.WHITE);
        card.setLayout(new BorderLayout(0, 6));
        card.setBorder(new EmptyBorder(14, 18, 14, 18));

        JLabel label = new JLabel(heading);
        label.setFont(Theme.FONT_SMALL_BOLD);
        label.setForeground(accent);

        card.add(label, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        return card;
    }

    // ===== Data =====

    private boolean isMine(Section section) {
        return section != null && section.getLecturer() != null
                && lecturer.getUserId().equals(section.getLecturer().getUserId());
    }

    private void loadData() {

        loading = true;
        Object selectedFilter = sectionFilter.getSelectedItem();

        sectionsModel.setRowCount(0);
        sectionFilter.removeAllItems();
        sectionFilter.addItem(ALL);

        int sectionTotal = 0;
        int studentTotal = 0;

        for (Section section : sectionManager.getAllSections()) {

            if (!isMine(section)) {
                continue;
            }

            int enrolled = registrationManager.getRegisteredStudentCount(section);
            sectionTotal++;
            studentTotal += enrolled;

            sectionsModel.addRow(new Object[]{
                    section.getSectionId(),
                    section.getCourse() == null ? "Unknown" : section.getCourse().getTitle(),
                    section.getCourse() == null ? "-" : section.getCourse().getCode(),
                    UiUtil.dayText(section.getDay()),
                    section.getStartTime(),
                    section.getEndTime(),
                    section.getCapacity(),
                    enrolled
            });

            sectionFilter.addItem(section.getSectionId());
        }

        if (selectedFilter != null) {
            sectionFilter.setSelectedItem(selectedFilter);
        }

        sectionsCount.setText(String.valueOf(sectionTotal));
        studentsCount.setText(String.valueOf(studentTotal));

        loading = false;
        loadStudents();
    }

    private void loadStudents() {

        studentsModel.setRowCount(0);
        Object filter = sectionFilter.getSelectedItem();

        for (Section section : sectionManager.getAllSections()) {

            if (!isMine(section)) {
                continue;
            }
            if (filter != null && !ALL.equals(filter)
                    && !filter.equals(section.getSectionId())) {
                continue;
            }

            for (Student student : registrationManager.getStudentsInSection(section)) {
                studentsModel.addRow(new Object[]{
                        student.getUserId(),
                        student.getName(),
                        student.getEmail(),
                        student.getPhone(),
                        section.getSectionId()
                });
            }
        }
    }
}
