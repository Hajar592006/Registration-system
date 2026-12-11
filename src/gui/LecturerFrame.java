
package gui;

import manager.AuthenticationManager;
import manager.SectionManager;
import manager.RegistrationManager;
import manager.StudentManager;
import service.UserFileManager;

import model.Lecturer;
import model.Section;
import model.Student;


import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class LecturerFrame extends JFrame {

    private AuthenticationManager auth;
    private Lecturer lecturer;

    private SectionManager sectionManager;
    private RegistrationManager registrationManager;
    private StudentManager studentManager;
    private UserFileManager userFileManager;
    private List<Lecturer> lecturers;

    private JTable sectionsTable;
    private JTable studentsTable;

    private DefaultTableModel sectionsModel;
    private DefaultTableModel studentsModel;

    private JLabel sectionsCount;
    private JLabel studentsCount;

    private final Color NAVY = new Color(25, 38, 60);
    private final Color BLUE = new Color(55, 105, 180);
    private final Color BACKGROUND = new Color(244, 247, 252);

    public LecturerFrame(
            AuthenticationManager auth,
            Lecturer lecturer,
            SectionManager sectionManager,
            RegistrationManager registrationManager,
            StudentManager studentManager,
            UserFileManager userFileManager,
            List<Lecturer> lecturers) {

        this.auth = auth;
        this.lecturer = lecturer;
        this.sectionManager = sectionManager;
        this.registrationManager = registrationManager;
        this.studentManager = studentManager;
        this.userFileManager = userFileManager;
        this.lecturers = lecturers;

        setTitle("Lecturer Dashboard");
        setSize(1050, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        buildDashboard();
        loadSections();
    }

    private void buildDashboard() {

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BACKGROUND);

        // HEADER

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(NAVY);
        header.setBorder(
                BorderFactory.createEmptyBorder(20, 30, 20, 30)
        );

        JLabel title = new JLabel(
                "Welcome, " + lecturer.getName()
        );

        title.setFont(new Font("Arial", Font.BOLD, 25));
        title.setForeground(Color.WHITE);

        JButton logoutButton = new JButton("Logout");

        logoutButton.setBackground(BLUE);
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setFocusPainted(false);

        logoutButton.addActionListener(e -> {

            auth.logout();
            dispose();

            LoginFrame login = new LoginFrame(
                    auth,
                    studentManager,
                    userFileManager,
                    lecturers,
                    sectionManager,
                    registrationManager
            );

            login.setVisible(true);
        });

        header.add(title, BorderLayout.WEST);
        header.add(logoutButton, BorderLayout.EAST);

        // LECTURER INFORMATION

        JPanel infoPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        infoPanel.setBackground(BACKGROUND);
        infoPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 25, 15, 25)
        );

        infoPanel.add(createInfoCard(
                "Department", lecturer.getDepartment()
        ));

        infoPanel.add(createInfoCard(
                "Academic Title", lecturer.getTitle()
        ));

        // STATISTICS

        JPanel stats = new JPanel(new GridLayout(1, 2, 15, 0));
        stats.setBackground(BACKGROUND);
        stats.setBorder(
                BorderFactory.createEmptyBorder(10, 25, 20, 25)
        );

        sectionsCount = new JLabel("0", SwingConstants.CENTER);
        studentsCount = new JLabel("0", SwingConstants.CENTER);

        stats.add(createStatCard(
                "Assigned Sections", sectionsCount
        ));

        stats.add(createStatCard(
                "Registered Students", studentsCount
        ));

        // SECTIONS TABLE

        sectionsModel = new DefaultTableModel(
                new String[]{
                        "Section ID",
                        "Course",
                        "Course Code",
                        "Day",
                        "Start Time",
                        "End Time",
                        "Capacity",
                        "Enrolled"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        sectionsTable = new JTable(sectionsModel);
        styleTable(sectionsTable);

        // STUDENTS TABLE

        studentsModel = new DefaultTableModel(
                new String[]{
                        "Student ID",
                        "Student Name",
                        "Email",
                        "Phone",
                        "Section ID"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        studentsTable = new JTable(studentsModel);
        styleTable(studentsTable);

        // TABS

        JTabbedPane tabs = new JTabbedPane();

        tabs.addTab(
                "My Sections & Schedule",
                new JScrollPane(sectionsTable)
        );

        tabs.addTab(
                "Students",
                new JScrollPane(studentsTable)
        );

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(BACKGROUND);

        center.add(infoPanel, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(BACKGROUND);
        content.setBorder(
                BorderFactory.createEmptyBorder(0, 25, 25, 25)
        );

        content.add(stats, BorderLayout.NORTH);
        content.add(tabs, BorderLayout.CENTER);

        center.add(content, BorderLayout.CENTER);

        root.add(header, BorderLayout.NORTH);
        root.add(center, BorderLayout.CENTER);

        setContentPane(root);
    }

    // INFORMATION CARD

    private JPanel createInfoCard(String heading, String value) {

        JPanel panel = new JPanel(new GridLayout(2, 1));

        panel.setBackground(Color.WHITE);
        panel.setBorder(
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        );

        JLabel label = new JLabel(heading);
        label.setForeground(Color.GRAY);

        JLabel data = new JLabel(
                value == null || value.isBlank()
                        ? "Not specified" : value
        );

        data.setFont(new Font("Arial", Font.BOLD, 16));

        panel.add(label);
        panel.add(data);

        return panel;
    }

    // STATISTICS CARD

    private JPanel createStatCard(String heading, JLabel number) {

        JPanel panel = new JPanel(new BorderLayout());

        panel.setBackground(Color.WHITE);
        panel.setBorder(
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        );

        JLabel label = new JLabel(
                heading, SwingConstants.CENTER
        );

        label.setForeground(Color.GRAY);

        number.setFont(new Font("Arial", Font.BOLD, 26));
        number.setForeground(BLUE);

        panel.add(label, BorderLayout.NORTH);
        panel.add(number, BorderLayout.CENTER);

        return panel;
    }

    // TABLE STYLE

    private void styleTable(JTable table) {

        table.setRowHeight(28);
        table.setFont(new Font("Arial", Font.PLAIN, 13));

        table.getTableHeader().setBackground(NAVY);
        table.getTableHeader().setForeground(Color.WHITE);

        table.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 12)
        );

        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
    }

    // LOAD LECTURER SECTIONS

    private void loadSections() {

        sectionsModel.setRowCount(0);
        studentsModel.setRowCount(0);

        int sectionTotal = 0;
        int studentTotal = 0;

        for (Section section : sectionManager.getAllSections()) {

            if (section == null ||
                    section.getLecturer() == null) {
                continue;
            }

            if (!lecturer.getUserId().equals(
                    section.getLecturer().getUserId())) {
                continue;
            }

            sectionTotal++;

            String courseName =
                    section.getCourse() == null
                            ? "Unknown"
                            : section.getCourse().getTitle();

            String courseCode =
                    section.getCourse() == null
                            ? "-"
                            : section.getCourse().getCode();

            int enrolled =
                    registrationManager.getRegisteredStudentCount(section);

            studentTotal += enrolled;

            sectionsModel.addRow(new Object[]{
                    section.getSectionId(),
                    courseName,
                    courseCode,
                    section.getDay(),
                    section.getStartTime(),
                    section.getEndTime(),
                    section.getCapacity(),
                    enrolled
            });

            List<Student> students =
                    registrationManager.getStudentsInSection(section);

            for (Student student : students) {

                if (student != null) {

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

        sectionsCount.setText(String.valueOf(sectionTotal));
        studentsCount.setText(String.valueOf(studentTotal));
    }
}
