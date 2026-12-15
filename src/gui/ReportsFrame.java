package gui;

import manager.CourseManager;
import manager.RegistrationManager;
import manager.SectionManager;

import model.Course;
import model.Registration;
import model.Section;

import enums.RegistrationStatus;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/** Admin reports: registered students, course enrollment and section occupancy. */
public class ReportsFrame extends JFrame {

    private final CourseManager courseManager;
    private final SectionManager sectionManager;
    private final RegistrationManager registrationManager;

    private DefaultTableModel registeredModel;
    private DefaultTableModel enrollmentModel;
    private DefaultTableModel sectionModel;

    private JLabel registeredTotal;
    private JLabel enrollmentTotal;
    private JLabel sectionTotal;

    public ReportsFrame(CourseManager courseManager,
                        SectionManager sectionManager,
                        RegistrationManager registrationManager) {

        this.courseManager = courseManager;
        this.sectionManager = sectionManager;
        this.registrationManager = registrationManager;

        Theme.install();

        setTitle("Reports");
        setSize(1000, 660);
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        registeredModel = readOnlyModel("Registration ID", "Student ID", "Student",
                "Course", "Section", "Semester", "Date");
        enrollmentModel = readOnlyModel("Course Code", "Course", "Credit Hours",
                "Enrolled Students");
        sectionModel = readOnlyModel("Section ID", "Course", "Lecturer", "Registered",
                "Available Seats", "Capacity");

        registeredTotal = totalLabel();
        enrollmentTotal = totalLabel();
        sectionTotal = totalLabel();

        Theme.Tabs tabs = new Theme.Tabs();
        tabs.addTab("Registered Students", reportPanel(registeredModel, registeredTotal));
        tabs.addTab("Course Enrollment", reportPanel(enrollmentModel, enrollmentTotal));
        tabs.addTab("Section Report", reportPanel(sectionModel, sectionTotal));

        Theme.RoundedButton refresh = Theme.primary("Refresh");
        refresh.addActionListener(e -> loadReports());

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(Theme.heading("Reports",
                "Live enrollment and registration figures"), BorderLayout.WEST);
        top.add(refresh, BorderLayout.EAST);

        JPanel body = Theme.body(new BorderLayout(0, 14));
        body.add(top, BorderLayout.NORTH);
        body.add(tabs, BorderLayout.CENTER);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BACKGROUND);
        root.add(Theme.headerBar("Reports", null), BorderLayout.NORTH);
        root.add(body, BorderLayout.CENTER);
        setContentPane(root);

        Theme.refreshOnFocus(this, this::loadReports);
        loadReports();
    }

    private DefaultTableModel readOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JLabel totalLabel() {
        JLabel l = new JLabel(" ");
        l.setFont(Theme.FONT_BOLD);
        l.setForeground(Theme.PRIMARY);
        return l;
    }

    private JPanel reportPanel(DefaultTableModel model, JLabel total) {
        JTable table = new JTable(model);
        Theme.styleTable(table);

        JPanel card = Theme.card(new BorderLayout(0, 12));
        card.add(Theme.scroll(table), BorderLayout.CENTER);
        card.add(total, BorderLayout.SOUTH);
        return card;
    }

    private void loadReports() {

        // ----- Registered students -----
        registeredModel.setRowCount(0);
        int active = 0;

        for (Registration r : registrationManager.getAllRegistrations()) {
            if (r == null || r.getStatus() != RegistrationStatus.REGISTERED
                    || r.getStudent() == null || r.getSection() == null) {
                continue;
            }

            active++;
            registeredModel.addRow(new Object[]{
                    r.getRegistrationId(),
                    r.getStudent().getUserId(),
                    r.getStudent().getName(),
                    UiUtil.courseText(r.getSection()),
                    r.getSection().getSectionId(),
                    r.getSemester(),
                    r.getRegistrationDate()
            });
        }
        registeredTotal.setText("Total active registrations: " + active);

        // ----- Course enrollment -----
        enrollmentModel.setRowCount(0);
        int enrolledTotal = 0;

        for (Course course : courseManager.getAllCourses()) {
            int count = 0;

            for (Section section : sectionManager.getAllSections()) {
                if (section.getCourse() != null
                        && section.getCourse().getCode().equals(course.getCode())) {
                    count += registrationManager.getRegisteredStudentCount(section);
                }
            }

            enrolledTotal += count;
            enrollmentModel.addRow(new Object[]{
                    course.getCode(), course.getTitle(), course.getCreditHours(), count});
        }
        enrollmentTotal.setText("Courses: " + courseManager.getAllCourses().size()
                + "   |   Total enrolled students: " + enrolledTotal);

        // ----- Sections -----
        sectionModel.setRowCount(0);

        for (Section section : sectionManager.getAllSections()) {
            sectionModel.addRow(new Object[]{
                    section.getSectionId(),
                    UiUtil.courseText(section),
                    UiUtil.lecturerText(section),
                    registrationManager.getRegisteredStudentCount(section),
                    registrationManager.getAvailableSeats(section),
                    section.getCapacity()
            });
        }
        sectionTotal.setText("Total sections: " + sectionManager.getAllSections().size());
    }
}
