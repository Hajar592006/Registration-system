
package gui;

import javax.swing.*;
import javax.swing.border.*;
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

public class LoginFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;

    private AuthenticationManager auth;
    private StudentManager studentManager;
    private UserFileManager userFileManager;
    private List<Lecturer> lecturers;

    private SectionManager sectionManager;
    private RegistrationManager registrationManager;

    private final Color NAVY = new Color(25, 38, 60);
    private final Color BLUE = new Color(55, 105, 180);
    private final Color BACKGROUND = new Color(244, 247, 252);
    private final Color TEXT = new Color(35, 48, 68);

    public LoginFrame(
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

        setTitle("University Registration System");
        setSize(950, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BACKGROUND);

        // =============== LEFT PANEL ===============

        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBackground(NAVY);
        leftPanel.setPreferredSize(new Dimension(340, 0));
        leftPanel.setBorder(
                BorderFactory.createEmptyBorder(100, 35, 50, 35)
        );

        JLabel logo = new JLabel(
                "<html><center>UNIVERSITY<br>REGISTRATION<br>SYSTEM</center></html>"
        );

        logo.setFont(new Font("Arial", Font.BOLD, 27));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel description = new JLabel(
                "<html><center>Manage your university<br>courses and registration<br>in one place.</center></html>"
        );

        description.setFont(new Font("Arial", Font.PLAIN, 15));
        description.setForeground(new Color(190, 205, 225));
        description.setAlignmentX(Component.CENTER_ALIGNMENT);

        leftPanel.add(Box.createVerticalGlue());
        leftPanel.add(logo);
        leftPanel.add(Box.createVerticalStrut(30));
        leftPanel.add(description);
        leftPanel.add(Box.createVerticalGlue());

        // =============== RIGHT PANEL ===============

        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(BACKGROUND);

        RoundedPanel loginCard = new RoundedPanel(25, Color.WHITE);

        loginCard.setLayout(new BoxLayout(loginCard, BoxLayout.Y_AXIS));
        loginCard.setPreferredSize(new Dimension(430, 430));

        loginCard.setBorder(
                BorderFactory.createEmptyBorder(40, 40, 35, 40)
        );

        // Heading

        JLabel welcomeLabel = new JLabel("Welcome Back!");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 27));
        welcomeLabel.setForeground(TEXT);
        welcomeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Please login to your account");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(Color.GRAY);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        loginCard.add(welcomeLabel);
        loginCard.add(Box.createVerticalStrut(10));
        loginCard.add(subtitle);
        loginCard.add(Box.createVerticalStrut(35));

        // Username

        JLabel usernameLabel = new JLabel("Username");
        usernameLabel.setFont(new Font("Arial", Font.BOLD, 14));
        usernameLabel.setForeground(TEXT);
        usernameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        usernameField = new JTextField();
        styleTextField(usernameField);

        loginCard.add(usernameLabel);
        loginCard.add(Box.createVerticalStrut(8));
        loginCard.add(usernameField);
        loginCard.add(Box.createVerticalStrut(22));

        // Password

        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(new Font("Arial", Font.BOLD, 14));
        passwordLabel.setForeground(TEXT);
        passwordLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        passwordField = new JPasswordField();
        styleTextField(passwordField);

        loginCard.add(passwordLabel);
        loginCard.add(Box.createVerticalStrut(8));
        loginCard.add(passwordField);
        loginCard.add(Box.createVerticalStrut(30));

        // Login Button

        loginButton = new JButton("LOGIN");
        loginButton.setFont(new Font("Arial", Font.BOLD, 15));
        loginButton.setForeground(Color.WHITE);
        loginButton.setBackground(BLUE);
        loginButton.setFocusPainted(false);
        loginButton.setBorderPainted(false);
        loginButton.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginButton.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 48)
        );
        loginButton.setPreferredSize(new Dimension(350, 48));

        loginButton.addMouseListener(new MouseAdapter() {

            public void mouseEntered(MouseEvent e) {
                loginButton.setBackground(
                        new Color(40, 85, 155)
                );
            }

            public void mouseExited(MouseEvent e) {
                loginButton.setBackground(BLUE);
            }
        });

        loginButton.addActionListener(e -> login());

        loginCard.add(loginButton);

        JLabel footer = new JLabel("University Registration System");
        footer.setFont(new Font("Arial", Font.PLAIN, 12));
        footer.setForeground(Color.GRAY);
        footer.setAlignmentX(Component.CENTER_ALIGNMENT);

        loginCard.add(Box.createVerticalStrut(25));
        loginCard.add(footer);

        rightPanel.add(loginCard);

        // =============== ADD PANELS ===============

        root.add(leftPanel, BorderLayout.WEST);
        root.add(rightPanel, BorderLayout.CENTER);

        add(root);

        getRootPane().setDefaultButton(loginButton);
    }

    // =============== TEXT FIELD STYLE ===============

    private void styleTextField(JTextField field) {

        field.setFont(new Font("Arial", Font.PLAIN, 15));
        field.setForeground(TEXT);
        field.setBackground(new Color(250, 251, 253));

        field.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(
                                new Color(215, 222, 232), 1, true
                        ),
                        BorderFactory.createEmptyBorder(10, 12, 10, 12)
                )
        );

        field.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 45)
        );
        field.setPreferredSize(new Dimension(350, 45));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    // =============== LOGIN FUNCTION ===============

    private void login() {

        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter username and password."
            );

            return;
        }

        boolean success = auth.login(username, password);

        if (success) {

            User currentUser = auth.getCurrentUser();

            if (currentUser.getRole() == Role.ADMIN) {

                AdminFrame adminFrame = new AdminFrame(
                        auth,
                        studentManager,
                        userFileManager,
                        lecturers,
                        sectionManager,
                        registrationManager
                );

                dispose();
                adminFrame.setVisible(true);

            } else if (currentUser instanceof Lecturer) {

                Lecturer lecturer = (Lecturer) currentUser;

                LecturerFrame lecturerFrame = new LecturerFrame(
                        auth,
                        lecturer,
                        sectionManager,
                        registrationManager,
                        studentManager,
                        userFileManager,
                        lecturers
                );

                dispose();
                lecturerFrame.setVisible(true);

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Login successful, but this dashboard is not available yet."
                );

                auth.logout();
            }

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Invalid username or password!",
                    "Login Failed",
                    JOptionPane.ERROR_MESSAGE
            );

            passwordField.setText("");
        }
    }

    // =============== ROUNDED PANEL ===============

    private class RoundedPanel extends JPanel {

        private int radius;
        private Color backgroundColor;

        public RoundedPanel(int radius, Color color) {

            this.radius = radius;
            this.backgroundColor = color;
            setOpaque(false);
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

            g2.dispose();

            super.paintComponent(g);
        }
    }
}
