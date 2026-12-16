package gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import manager.AuthenticationManager;
import manager.CourseManager;
import manager.RegistrationManager;
import manager.SectionManager;
import manager.StudentManager;

import service.UserFileManager;

import model.Lecturer;
import model.Registration;
import model.User;

import enums.Permission;
import enums.RegistrationStatus;
import enums.Role;

public class AdminFrame extends JFrame {

    private final AuthenticationManager auth;
    private final StudentManager studentManager;
    private final UserFileManager userFileManager;
    private final List<Lecturer> lecturers;
    private final SectionManager sectionManager;
    private final RegistrationManager registrationManager;
    private final CourseManager courseManager;


    private final Map<String, JFrame> openWindows = new LinkedHashMap<>();

    private JLabel studentsStat;
    private JLabel lecturersStat;
    private JLabel coursesStat;
    private JLabel sectionsStat;
    private JLabel registrationsStat;

    private boolean denied = false;


    public AdminFrame(AuthenticationManager auth,
                      StudentManager studentManager,
                      UserFileManager userFileManager,
                      List<Lecturer> lecturers,
                      SectionManager sectionManager,
                      RegistrationManager registrationManager) {
        this(auth, studentManager, userFileManager, lecturers,
                sectionManager, registrationManager, new CourseManager());
    }

    public AdminFrame(AuthenticationManager auth,
                      StudentManager studentManager,
                      UserFileManager userFileManager,
                      List<Lecturer> lecturers,
                      SectionManager sectionManager,
                      RegistrationManager registrationManager,
                      CourseManager courseManager) {

        this.auth = auth;
        this.studentManager = studentManager;
        this.userFileManager = userFileManager;
        this.lecturers = lecturers;
        this.sectionManager = sectionManager;
        this.registrationManager = registrationManager;
        this.courseManager = courseManager;

        User current = auth.getCurrentUser();

        if (current == null || current.getRole() != Role.ADMIN
                || !auth.checkRoleAndPermissions(Role.ADMIN, Permission.MANAGE_USERS)) {
            denied = true;
            Dialogs.error(null, "Access Denied: Admin only!");
            auth.logout();
            dispose();
            return;
        }

        Theme.install();

        setTitle("University Registration System - Admin");
        setSize(1100, 700);
        setMinimumSize(new Dimension(980, 640));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BACKGROUND);
        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(buildContent(current), BorderLayout.CENTER);
        setContentPane(root);

        Theme.refreshOnFocus(this, this::refreshStats);
        refreshStats();
    }

    @Override
    public void setVisible(boolean visible) {
        if (denied) {
            return;
        }
        super.setVisible(visible);
    }



    private JPanel buildSidebar() {

        JPanel sidebar = Theme.sidebar("UNIVERSITY\nREGISTRATION\nSYSTEM", 245);

        Theme.RoundedButton users = Theme.sidebar("User Management");
        Theme.RoundedButton courses = Theme.sidebar("Course Management");
        Theme.RoundedButton sections = Theme.sidebar("Section Management");
        Theme.RoundedButton registrations = Theme.sidebar("Registrations");
        Theme.RoundedButton reports = Theme.sidebar("Reports");
        Theme.RoundedButton logout = Theme.danger("Logout");
        logout.setAlignmentX(Component.LEFT_ALIGNMENT);
        logout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));

        users.addActionListener(e -> openUsers());
        courses.addActionListener(e -> openCourses());
        sections.addActionListener(e -> openSections());
        registrations.addActionListener(e -> openRegistrations());
        reports.addActionListener(e -> openReports());
        logout.addActionListener(e -> logout());

        JButton[] items = {users, courses, sections, registrations, reports};
        for (int i = 0; i < items.length; i++) {
            if (i > 0) {
                sidebar.add(Box.createVerticalStrut(10));
            }
            sidebar.add(items[i]);
        }

        Theme.RoundedButton profile = Theme.sidebar("Edit Profile");
        profile.addActionListener(e -> ProfileDialog.edit(this, auth, studentManager, userFileManager, lecturers));
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(profile);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(logout);
        return sidebar;
    }



    private JPanel buildContent(User current) {

        JPanel content = new JPanel(new BorderLayout(0, 28));
        content.setBackground(Theme.BACKGROUND);
        content.setBorder(new EmptyBorder(32, 38, 32, 38));


        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel welcome = new JLabel("Welcome, " + current.getName() + "!");
        welcome.setFont(Theme.FONT_TITLE);
        welcome.setForeground(Theme.TEXT);

        JLabel subtitle = Theme.hint("University Course Registration System");

        JPanel titles = new JPanel();
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.setOpaque(false);
        titles.add(welcome);
        titles.add(Box.createVerticalStrut(6));
        titles.add(subtitle);

        header.add(titles, BorderLayout.WEST);
        header.add(Theme.centered(Theme.badge("ADMIN", Theme.PRIMARY)), BorderLayout.EAST);


        JPanel cards = new JPanel(new GridLayout(2, 3, 20, 20));
        cards.setOpaque(false);

        cards.add(moduleCard("01", "User Management",
                "Add, update and delete students and lecturers",
                Theme.ACCENT_BLUE, this::openUsers));

        cards.add(moduleCard("02", "Course Management",
                "Add, update, delete and search courses",
                Theme.ACCENT_GREEN, this::openCourses));

        cards.add(moduleCard("03", "Section Management",
                "Create sections, assign lecturers and set capacity",
                Theme.ACCENT_PURPLE, this::openSections));

        cards.add(moduleCard("04", "Registrations",
                "Register or drop students from sections",
                Theme.PRIMARY, this::openRegistrations));

        cards.add(moduleCard("05", "Reports",
                "Enrollment and registration reports",
                Theme.ACCENT_GOLD, this::openReports));

        cards.add(statsCard());

        content.add(header, BorderLayout.NORTH);
        content.add(cards, BorderLayout.CENTER);
        return content;
    }

    private JPanel moduleCard(String number, String title, String description,
                              Color accent, Runnable action) {

        Theme.RoundedPanel card = new Theme.RoundedPanel(20, Theme.WHITE);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(24, 24, 24, 24));

        JLabel num = new JLabel(number);
        num.setFont(Theme.FONT_BOLD);
        num.setForeground(accent);

        JLabel name = new JLabel(title);
        name.setFont(new Font("Arial", Font.BOLD, 19));
        name.setForeground(Theme.TEXT);

        JTextArea desc = Theme.wrapText(description, Theme.TEXT_SECONDARY);

        JPanel text = new JPanel();
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.setOpaque(false);
        name.setAlignmentX(Component.LEFT_ALIGNMENT);
        desc.setAlignmentX(Component.LEFT_ALIGNMENT);
        text.add(name);
        text.add(Box.createVerticalStrut(10));
        text.add(desc);

        card.add(num, BorderLayout.NORTH);
        card.add(text, BorderLayout.CENTER);
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                card.setBackground(Theme.TINT);
                card.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                card.setBackground(Theme.WHITE);
                card.repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                action.run();
            }
        });

        return card;
    }

    private JPanel statsCard() {

        Theme.RoundedPanel card = new Theme.RoundedPanel(20, Theme.NAVY, false);
        card.setLayout(new BorderLayout(0, 14));
        card.setBorder(new EmptyBorder(24, 24, 24, 24));

        JLabel title = new JLabel("System Overview");
        title.setFont(new Font("Arial", Font.BOLD, 19));
        title.setForeground(Theme.WHITE);

        studentsStat = statValue();
        lecturersStat = statValue();
        coursesStat = statValue();
        sectionsStat = statValue();
        registrationsStat = statValue();

        JPanel rows = new JPanel(new GridLayout(5, 2, 8, 6));
        rows.setOpaque(false);
        addStat(rows, "Students", studentsStat);
        addStat(rows, "Lecturers", lecturersStat);
        addStat(rows, "Courses", coursesStat);
        addStat(rows, "Sections", sectionsStat);
        addStat(rows, "Registrations", registrationsStat);

        card.add(title, BorderLayout.NORTH);
        card.add(rows, BorderLayout.CENTER);
        return card;
    }

    private JLabel statValue() {
        JLabel l = new JLabel("0", SwingConstants.RIGHT);
        l.setFont(new Font("Arial", Font.BOLD, 16));
        l.setForeground(Theme.WHITE);
        return l;
    }

    private void addStat(JPanel rows, String name, JLabel value) {
        JLabel l = new JLabel(name);
        l.setFont(Theme.FONT);
        l.setForeground(new Color(190, 205, 225));
        rows.add(l);
        rows.add(value);
    }

    private void refreshStats() {
        studentsStat.setText(String.valueOf(studentManager.getStudents().size()));
        lecturersStat.setText(String.valueOf(lecturers.size()));
        coursesStat.setText(String.valueOf(courseManager.getAllCourses().size()));
        sectionsStat.setText(String.valueOf(sectionManager.getAllSections().size()));

        int active = 0;
        for (Registration r : registrationManager.getAllRegistrations()) {
            if (r != null && r.getStatus() == RegistrationStatus.REGISTERED) {
                active++;
            }
        }
        registrationsStat.setText(String.valueOf(active));
    }



    private void openUsers() {
        if (!auth.hasPermission(Permission.MANAGE_USERS)) {
            Dialogs.error(this, "Access denied.");
            return;
        }
        open("users", () -> new UserManagementFrame(auth, studentManager,
                userFileManager, lecturers, sectionManager, registrationManager));
    }

    private void openCourses() {
        if (!auth.hasPermission(Permission.MANAGE_COURSES)) {
            Dialogs.error(this, "Access denied.");
            return;
        }
        open("courses", () -> new CourseFrame(courseManager, sectionManager));
    }

    private void openSections() {
        if (!auth.hasPermission(Permission.MANAGE_SECTIONS)) {
            Dialogs.error(this, "Access denied.");
            return;
        }
        open("sections", () -> new SectionFrame(sectionManager, courseManager,
                lecturers, registrationManager));
    }

    private void openRegistrations() {
        if (!auth.hasPermission(Permission.MANAGE_USERS)) {
            Dialogs.error(this, "Access denied.");
            return;
        }
        open("registrations", () -> new RegistrationFrame(registrationManager,
                studentManager, sectionManager));
    }

    private void openReports() {
        if (!auth.hasPermission(Permission.GENERATE_REPORTS)) {
            Dialogs.error(this, "Access denied.");
            return;
        }
        open("reports", () -> new ReportsFrame(courseManager, sectionManager,
                registrationManager));
    }


    private void open(String key, Supplier<JFrame> factory) {

        JFrame existing = openWindows.get(key);

        if (existing != null && existing.isDisplayable()) {
            existing.setState(Frame.NORMAL);
            existing.toFront();
            existing.requestFocus();
            return;
        }

        JFrame frame = factory.get();
        openWindows.put(key, frame);
        frame.setVisible(true);
    }



    private void logout() {

        if (!Dialogs.confirm(this, "Logout", "Are you sure you want to logout?")) {
            return;
        }

        for (JFrame frame : openWindows.values()) {
            frame.dispose();
        }
        openWindows.clear();

        auth.logout();
        dispose();

        LoginFrame.showLogin(auth, studentManager, userFileManager, lecturers,
                sectionManager, registrationManager, courseManager);
    }
}
