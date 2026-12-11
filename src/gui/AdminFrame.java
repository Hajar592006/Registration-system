
package gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

import manager.AuthenticationManager;
import manager.StudentManager;
import manager.SectionManager;
import manager.RegistrationManager;

import service.UserFileManager;

import model.User;
import model.Lecturer;

import enums.Role;

public class AdminFrame extends JFrame {

    private AuthenticationManager auth;
    private StudentManager studentManager;
    private UserFileManager userFileManager;
    private List<Lecturer> lecturers;

    private SectionManager sectionManager;
    private RegistrationManager registrationManager;

    private JPanel contentPanel;

    private final Color NAVY = new Color(25, 38, 60);
    private final Color BLUE = new Color(55, 105, 180);
    private final Color BACKGROUND = new Color(244, 247, 252);
    private final Color TEXT = new Color(35, 48, 68);

    public AdminFrame(
            AuthenticationManager auth,
            StudentManager studentManager,
            UserFileManager userFileManager,
            List<Lecturer> lecturers,
            SectionManager sectionManager,
            RegistrationManager registrationManager) {

        this.auth = auth;
        this.studentManager = studentManager;
        this.userFileManager = userFileManager;
        this.lecturers = lecturers;
        this.sectionManager = sectionManager;
        this.registrationManager = registrationManager;

        User currentUser = auth.getCurrentUser();

        if (currentUser == null || currentUser.getRole() != Role.ADMIN) {

            JOptionPane.showMessageDialog(
                    null,
                    "Access Denied: Admin only!"
            );

            auth.logout();
            dispose();
            return;
        }

        setTitle("University Registration System - Admin");
        setSize(1100, 700);
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BACKGROUND);

        // ================= SIDEBAR =================

        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(NAVY);
        sidebar.setPreferredSize(new Dimension(245, 0));
        sidebar.setBorder(
                BorderFactory.createEmptyBorder(30, 17, 25, 17)
        );

        JLabel logo = new JLabel(
                "<html><center>UNIVERSITY<br>REGISTRATION<br>SYSTEM</center></html>"
        );

        logo.setFont(new Font("Arial", Font.BOLD, 19));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(45));

        JButton usersButton = createMenuButton("User Management");
        JButton coursesButton = createMenuButton("Course Management");
        JButton sectionsButton = createMenuButton("Section Management");
        JButton reportsButton = createMenuButton("Reports");

        sidebar.add(usersButton);
        sidebar.add(Box.createVerticalStrut(13));
        sidebar.add(coursesButton);
        sidebar.add(Box.createVerticalStrut(13));
        sidebar.add(sectionsButton);
        sidebar.add(Box.createVerticalStrut(13));
        sidebar.add(reportsButton);

        sidebar.add(Box.createVerticalGlue());

        JButton logoutButton = createMenuButton("Logout");
        logoutButton.setBackground(new Color(170, 65, 75));

        sidebar.add(logoutButton);

        // ================= MAIN CONTENT =================

        contentPanel = new JPanel(new BorderLayout(0, 30));
        contentPanel.setBackground(BACKGROUND);
        contentPanel.setBorder(
                BorderFactory.createEmptyBorder(35, 40, 35, 40)
        );

        // Header

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel heading = new JPanel();
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.setOpaque(false);

        JLabel welcome = new JLabel(
                "Welcome, " + currentUser.getName() + "!"
        );

        welcome.setFont(new Font("Arial", Font.BOLD, 30));
        welcome.setForeground(TEXT);

        JLabel subtitle = new JLabel(
                "University Course Registration System"
        );

        subtitle.setFont(new Font("Arial", Font.PLAIN, 15));
        subtitle.setForeground(new Color(120, 130, 145));

        heading.add(welcome);
        heading.add(Box.createVerticalStrut(8));
        heading.add(subtitle);

        JLabel roleLabel = new JLabel(" ADMIN ");
        roleLabel.setOpaque(true);
        roleLabel.setBackground(new Color(222, 235, 255));
        roleLabel.setForeground(BLUE);
        roleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        roleLabel.setBorder(
                BorderFactory.createEmptyBorder(10, 16, 10, 16)
        );

        header.add(heading, BorderLayout.WEST);
        header.add(roleLabel, BorderLayout.EAST);

        // Cards

        JPanel cards = new JPanel(new GridLayout(2, 2, 22, 22));
        cards.setOpaque(false);

        cards.add(createCard(
                "01",
                "User Management",
                "Manage students and lecturers",
                new Color(65, 125, 210),
                () -> openUserManagement()
        ));

        cards.add(createCard(
                "02",
                "Course Management",
                "Add, update, delete and search courses",
                new Color(35, 160, 125),
                () -> showModule(
                        "Course Management",
                        "Manage university courses."
                )
        ));

        cards.add(createCard(
                "03",
                "Section Management",
                "Create sections and assign lecturers",
                new Color(145, 105, 205),
                () -> showModule(
                        "Section Management",
                        "Create sections, assign lecturers and set capacity."
                )
        ));

        cards.add(createCard(
                "04",
                "Reports",
                "View enrollment and registration reports",
                new Color(220, 155, 55),
                () -> showModule(
                        "Reports",
                        "View registered students and course enrollment."
                )
        ));

        contentPanel.add(header, BorderLayout.NORTH);
        contentPanel.add(cards, BorderLayout.CENTER);

        // ================= BUTTON ACTIONS =================

        usersButton.addActionListener(e -> openUserManagement());

        coursesButton.addActionListener(e ->
                showModule(
                        "Course Management",
                        "Manage university courses."
                )
        );

        sectionsButton.addActionListener(e ->
                showModule(
                        "Section Management",
                        "Create sections, assign lecturers and set capacity."
                )
        );

        reportsButton.addActionListener(e ->
                showModule(
                        "Reports",
                        "View registered students and course enrollment."
                )
        );

        logoutButton.addActionListener(e -> logout());

        root.add(sidebar, BorderLayout.WEST);
        root.add(contentPanel, BorderLayout.CENTER);

        add(root);
    }

    // ================= OPEN USER MANAGEMENT =================

    private void openUserManagement() {

        UserManagementFrame frame = new UserManagementFrame(
                auth,
                studentManager,
                userFileManager,
                lecturers
        );

        frame.setVisible(true);
    }

    // ================= MENU BUTTON =================

    private JButton createMenuButton(String text) {

        JButton button = new JButton(text);

        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(43, 59, 82));

        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setMaximumSize(new Dimension(220, 52));
        button.setPreferredSize(new Dimension(210, 52));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);

        button.addMouseListener(new MouseAdapter() {

            public void mouseEntered(MouseEvent e) {
                button.setBackground(BLUE);
            }

            public void mouseExited(MouseEvent e) {

                if (!text.equals("Logout")) {
                    button.setBackground(new Color(43, 59, 82));
                }
            }
        });

        return button;
    }

    // ================= DASHBOARD CARD =================

    private JPanel createCard(
            String number,
            String title,
            String description,
            Color accent,
            Runnable action) {

        RoundedPanel card = new RoundedPanel(22, Color.WHITE);

        card.setLayout(new BorderLayout(10, 15));
        card.setBorder(
                BorderFactory.createEmptyBorder(25, 25, 25, 25)
        );

        JLabel numberLabel = new JLabel(number);
        numberLabel.setFont(new Font("Arial", Font.BOLD, 15));
        numberLabel.setForeground(accent);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(TEXT);

        JLabel descriptionLabel = new JLabel(
                "<html>" + description + "</html>"
        );

        descriptionLabel.setFont(
                new Font("Arial", Font.PLAIN, 14)
        );

        descriptionLabel.setForeground(
                new Color(120, 130, 145)
        );

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(numberLabel, BorderLayout.WEST);

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);

        textPanel.add(titleLabel);
        textPanel.add(Box.createVerticalStrut(13));
        textPanel.add(descriptionLabel);

        card.add(top, BorderLayout.NORTH);
        card.add(textPanel, BorderLayout.CENTER);

        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        card.addMouseListener(new MouseAdapter() {

            public void mouseEntered(MouseEvent e) {
                card.setBackground(new Color(238, 244, 253));
                card.repaint();
            }

            public void mouseExited(MouseEvent e) {
                card.setBackground(Color.WHITE);
                card.repaint();
            }

            public void mouseClicked(MouseEvent e) {
                action.run();
            }
        });

        return card;
    }

    // ================= MODULE PAGE =================

    private void showModule(String title, String description) {

        contentPanel.removeAll();

        JPanel modulePanel = new JPanel(new GridBagLayout());
        modulePanel.setBackground(BACKGROUND);

        JPanel box = new RoundedPanel(20, Color.WHITE);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setBorder(
                BorderFactory.createEmptyBorder(35, 45, 35, 45)
        );

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 27));
        titleLabel.setForeground(TEXT);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel descriptionLabel = new JLabel(description);
        descriptionLabel.setFont(new Font("Arial", Font.PLAIN, 15));
        descriptionLabel.setForeground(Color.GRAY);
        descriptionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton backButton = new JButton("Back to Dashboard");
        backButton.setFont(new Font("Arial", Font.BOLD, 14));
        backButton.setBackground(BLUE);
        backButton.setForeground(Color.WHITE);
        backButton.setFocusPainted(false);
        backButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        backButton.addActionListener(e -> showDashboard());

        box.add(titleLabel);
        box.add(Box.createVerticalStrut(18));
        box.add(descriptionLabel);
        box.add(Box.createVerticalStrut(30));
        box.add(backButton);

        modulePanel.add(box);

        contentPanel.add(modulePanel, BorderLayout.CENTER);

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    // ================= RETURN TO DASHBOARD =================

    private void showDashboard() {

        dispose();

        AdminFrame frame = new AdminFrame(
                auth,
                studentManager,
                userFileManager,
                lecturers,
                sectionManager,
                registrationManager
        );

        frame.setVisible(true);
    }

    // ================= LOGOUT =================

    private void logout() {

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to logout?",
                "Logout",
                JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {

            auth.logout();
            dispose();

            LoginFrame loginFrame = new LoginFrame(
                    auth,
                    studentManager,
                    userFileManager,
                    lecturers,
                    sectionManager,
                    registrationManager
            );

            loginFrame.setVisible(true);
        }
    }

    // ================= ROUNDED PANEL =================

    private class RoundedPanel extends JPanel {

        private int radius;
        private Color backgroundColor;

        public RoundedPanel(int radius, Color color) {
            this.radius = radius;
            this.backgroundColor = color;
            setOpaque(false);
        }

        @Override
        public void setBackground(Color color) {
            super.setBackground(color);
            backgroundColor = color;
        }

        @Override
        protected void paintComponent(Graphics g) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(backgroundColor);

            g2.fillRoundRect(
                    0, 0, getWidth(), getHeight(),
                    radius, radius
            );

            g2.setColor(new Color(225, 230, 238));

            g2.drawRoundRect(
                    0, 0, getWidth() - 1, getHeight() - 1,
                    radius, radius
            );

            g2.dispose();

            super.paintComponent(g);
        }
    }
}
