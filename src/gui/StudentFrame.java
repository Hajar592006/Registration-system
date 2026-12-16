package gui;

import manager.RegistrationManager;
import manager.SectionManager;
import manager.StudentManager;

import model.Section;
import model.Student;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;


public class StudentFrame extends JFrame {

    private final StudentManager studentManager;
    private final Student currentStudent;
    private final SectionManager sectionManager;
    private final RegistrationManager registrationManager;
    private final Runnable logoutAction;
    private final java.util.function.BooleanSupplier editProfileAction;

    private DefaultTableModel sectionsModel;
    private DefaultTableModel registrationsModel;
    private JTable sectionsTable;
    private JTable registrationsTable;
    private JTextField searchField;
    private JLabel summaryLabel;

    private Theme.Tabs tabs;

    public StudentFrame(StudentManager studentManager,
                        Student currentStudent,
                        SectionManager sectionManager,
                        RegistrationManager registrationManager,
                        Runnable logoutAction, java.util.function.BooleanSupplier editProfileAction) {

        this.studentManager = studentManager;
        this.currentStudent = currentStudent;
        this.sectionManager = sectionManager;
        this.registrationManager = registrationManager;
        this.logoutAction = logoutAction;
        this.editProfileAction = editProfileAction;

        Theme.install();

        setTitle("Student Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1150, 700);
        setMinimumSize(new Dimension(1000, 620));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BACKGROUND);
        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(buildContent(), BorderLayout.CENTER);
        setContentPane(root);

        Theme.refreshOnFocus(this, this::refreshAll);
        refreshAll();
    }



    private JPanel buildSidebar() {

        JPanel sidebar = Theme.sidebar("REGISTRATION\nSYSTEM", 230);

        Theme.RoundedButton sections = Theme.sidebar("Available Sections");
        Theme.RoundedButton registrations = Theme.sidebar("My Registrations");
        Theme.RoundedButton profile = Theme.sidebar("My Profile");
        Theme.RoundedButton logout = Theme.danger("Logout");
        logout.setAlignmentX(Component.LEFT_ALIGNMENT);
        logout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));

        sections.addActionListener(e -> tabs.select("Available Sections"));
        registrations.addActionListener(e -> {
            refreshMyRegistrations();
            tabs.select("My Registrations");
        });
        profile.addActionListener(e -> tabs.select("My Profile"));
        logout.addActionListener(e -> logout());

        sidebar.add(sections);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(registrations);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(profile);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(logout);
        return sidebar;
    }

    private void logout() {
        if (!Dialogs.confirm(this, "Logout", "Are you sure you want to log out?")) {
            return;
        }
        dispose();
        if (logoutAction != null) {
            logoutAction.run();
        }
    }



    private JPanel buildContent() {

        JPanel main = new JPanel(new BorderLayout(0, 18));
        main.setBackground(Theme.BACKGROUND);
        main.setBorder(new EmptyBorder(26, 28, 26, 28));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(Theme.heading("Welcome, " + currentStudent.getName(),
                "View sections and manage your course registrations"), BorderLayout.WEST);
        header.add(Theme.centered(Theme.badge("STUDENT", Theme.PRIMARY)), BorderLayout.EAST);

        tabs = new Theme.Tabs();
        tabs.setBarVisible(false);
        tabs.addTab("Available Sections", buildSectionsTab());
        tabs.addTab("My Registrations", buildRegistrationsTab());
        tabs.addTab("My Profile", buildProfileTab());

        main.add(header, BorderLayout.NORTH);
        main.add(tabs, BorderLayout.CENTER);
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

    private JPanel buildSectionsTab() {

        JPanel card = Theme.card(new BorderLayout(0, 12));

        sectionsModel = readOnlyModel("Section ID", "Course", "Lecturer", "Day",
                "Time", "Available Seats", "Status");
        sectionsTable = new JTable(sectionsModel);
        Theme.styleTable(sectionsTable);

        searchField = Theme.textField(16);
        searchField.addActionListener(e -> refreshAvailableSections());

        Theme.RoundedButton search = Theme.secondary("Search");
        Theme.RoundedButton refresh = Theme.secondary("Refresh");
        Theme.RoundedButton register = Theme.primary("Register");

        search.addActionListener(e -> refreshAvailableSections());
        refresh.addActionListener(e -> {
            searchField.setText("");
            refreshAvailableSections();
        });
        register.addActionListener(e -> registerSelectedSection());

        JPanel left = Theme.row(false, Theme.hint("Course:"), searchField, search);
        JPanel right = Theme.row(true, refresh, register);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(left, BorderLayout.WEST);
        top.add(right, BorderLayout.EAST);

        card.add(top, BorderLayout.NORTH);
        card.add(Theme.scroll(sectionsTable), BorderLayout.CENTER);
        return card;
    }

    private JPanel buildRegistrationsTab() {

        JPanel card = Theme.card(new BorderLayout(0, 12));

        registrationsModel = readOnlyModel("Section ID", "Course", "Lecturer", "Day",
                "Time", "Credit Hours");
        registrationsTable = new JTable(registrationsModel);
        Theme.styleTable(registrationsTable);

        summaryLabel = Theme.hint(" ");

        Theme.RoundedButton refresh = Theme.secondary("Refresh");
        Theme.RoundedButton drop = Theme.danger("Drop Section");
        refresh.addActionListener(e -> refreshMyRegistrations());
        drop.addActionListener(e -> dropSelectedSection());

        JPanel right = Theme.row(true, refresh, drop);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(summaryLabel, BorderLayout.WEST);
        top.add(right, BorderLayout.EAST);

        card.add(top, BorderLayout.NORTH);
        card.add(Theme.scroll(registrationsTable), BorderLayout.CENTER);
        return card;
    }

    private JPanel buildProfileTab() {

        JPanel card = Theme.card(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.anchor = GridBagConstraints.NORTHWEST;
        c.insets = new Insets(8, 10, 8, 24);

        String[][] rows = {
                {"Student ID", currentStudent.getUserId()},
                {"Name", currentStudent.getName()},
                {"Email", currentStudent.getEmail()},
                {"Phone", currentStudent.getPhone()},
                {"Username", currentStudent.getUsername()},
                {"Major", currentStudent.getMajor()}
        };

        JLabel[] values = new JLabel[rows.length];
        for (int i = 0; i < rows.length; i++) {
            JLabel label = new JLabel(rows[i][0]);
            label.setFont(Theme.FONT_BOLD);
            label.setForeground(Theme.TEXT);

            JLabel value = new JLabel(rows[i][1] == null ? "" : rows[i][1]);
            values[i] = value;
            value.setFont(Theme.FONT);
            value.setForeground(Theme.TEXT_SECONDARY);

            c.gridy = i;
            c.gridx = 0;
            c.weightx = 0;
            card.add(label, c);
            c.gridx = 1;
            c.weightx = 1;
            card.add(value, c);
        }


        Theme.RoundedButton edit = Theme.primary("Edit Profile");
        edit.addActionListener(e -> {
            if (editProfileAction.getAsBoolean()) {
                values[1].setText(currentStudent.getName());
                values[2].setText(currentStudent.getEmail());
                values[3].setText(currentStudent.getPhone());
                values[4].setText(currentStudent.getUsername());
            }
        });
        c.gridy = rows.length;
        c.gridx = 0;
        card.add(edit, c);
        c.gridy = rows.length + 1;
        c.gridx = 0;
        c.weighty = 1;
        card.add(Box.createVerticalGlue(), c);
        return card;
    }



    private void refreshAll() {
        refreshAvailableSections();
        refreshMyRegistrations();
    }

    private void refreshAvailableSections() {

        String filter = searchField.getText().trim().toLowerCase();
        int selected = sectionsTable.getSelectedRow();
        sectionsModel.setRowCount(0);

        for (Section section : sectionManager.getAllSections()) {

            if (!filter.isEmpty()) {
                String text = UiUtil.courseText(section).toLowerCase();
                if (!text.contains(filter)) {
                    continue;
                }
            }

            int seats = registrationManager.getAvailableSeats(section);

            String status;
            if (registrationManager.isStudentRegistered(currentStudent, section)) {
                status = "Registered";
            } else if (seats == 0) {
                status = "Full";
            } else {
                status = "Open";
            }

            sectionsModel.addRow(new Object[]{
                    section.getSectionId(),
                    UiUtil.courseText(section),
                    UiUtil.lecturerText(section),
                    UiUtil.dayText(section.getDay()),
                    UiUtil.timeText(section),
                    seats,
                    status
            });
        }

        if (selected >= 0 && selected < sectionsModel.getRowCount()) {
            sectionsTable.setRowSelectionInterval(selected, selected);
        }
    }

    private void refreshMyRegistrations() {

        int selected = registrationsTable.getSelectedRow();
        registrationsModel.setRowCount(0);
        int credits = 0;

        for (Section section : registrationManager.getStudentSections(currentStudent)) {

            int hours = section.getCourse() == null ? 0 : section.getCourse().getCreditHours();
            credits += hours;

            registrationsModel.addRow(new Object[]{
                    section.getSectionId(),
                    UiUtil.courseText(section),
                    UiUtil.lecturerText(section),
                    UiUtil.dayText(section.getDay()),
                    UiUtil.timeText(section),
                    hours
            });
        }

        summaryLabel.setText("Registered sections: " + registrationsModel.getRowCount()
                + "   |   Total credit hours: " + credits);

        if (selected >= 0 && selected < registrationsModel.getRowCount()) {
            registrationsTable.setRowSelectionInterval(selected, selected);
        }
    }



    private void registerSelectedSection() {

        int row = sectionsTable.getSelectedRow();
        if (row < 0) {
            Dialogs.error(this, "Please select a section first.");
            return;
        }

        String sectionId = sectionsModel.getValueAt(row, 0).toString();
        Section section = sectionManager.findSectionById(sectionId);

        if (section == null) {
            Dialogs.error(this, "Section not found.");
            return;
        }

        if (currentStudent.registerForSection(section, registrationManager)) {
            refreshAll();
            Dialogs.success(this, "Registration completed successfully.");
        } else {
            Dialogs.error(this, UiUtil.explainRegistrationFailure(
                    registrationManager, currentStudent, section));
        }
    }

    private void dropSelectedSection() {

        int row = registrationsTable.getSelectedRow();
        if (row < 0) {
            Dialogs.error(this, "Please select a registered section first.");
            return;
        }

        String sectionId = registrationsModel.getValueAt(row, 0).toString();
        Section section = sectionManager.findSectionById(sectionId);

        if (section == null) {
            Dialogs.error(this, "Section not found.");
            return;
        }

        if (!Dialogs.confirm(this, "Confirm Drop",
                "Are you sure you want to drop section " + sectionId + "?")) {
            return;
        }

        if (currentStudent.withdrawFromSection(section, registrationManager)) {
            refreshAll();
            Dialogs.success(this, "Section dropped successfully.");
        } else {
            Dialogs.error(this, "Could not drop this section.");
        }
    }
}
