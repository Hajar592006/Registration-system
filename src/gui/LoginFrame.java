package gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

import manager.AuthenticationManager;
import manager.CourseManager;
import manager.RegistrationManager;
import manager.SectionManager;
import manager.StudentManager;

import model.Lecturer;
import model.Student;
import model.User;

import enums.Role;

import service.UserFileManager;

public class LoginFrame extends JFrame {

    private final AuthenticationManager auth;
    private final StudentManager studentManager;
    private final UserFileManager userFileManager;
    private final List<Lecturer> lecturers;
    private final SectionManager sectionManager;
    private final RegistrationManager registrationManager;
    private final CourseManager courseManager;

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JLabel errorLabel;

    /**
     * Legacy constructor (kept so the old Main.java still compiles).
     * Prefer the 7-argument one so every screen shares the same CourseManager.
     */
    public LoginFrame(AuthenticationManager auth,
                      StudentManager studentManager,
                      UserFileManager userFileManager,
                      List<Lecturer> lecturers,
                      SectionManager sectionManager,
                      RegistrationManager registrationManager) {
        this(auth, studentManager, userFileManager, lecturers,
                sectionManager, registrationManager, new CourseManager());
    }

    public LoginFrame(AuthenticationManager auth,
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

        Theme.install();

        setTitle("University Registration System");
        setSize(950, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BACKGROUND);
        root.add(buildBrandPanel(), BorderLayout.WEST);
        root.add(buildLoginPanel(), BorderLayout.CENTER);

        setContentPane(root);
    }

    /** Opens a fresh login window (used by every logout button). */
    public static void showLogin(AuthenticationManager auth,
                                 StudentManager studentManager,
                                 UserFileManager userFileManager,
                                 List<Lecturer> lecturers,
                                 SectionManager sectionManager,
                                 RegistrationManager registrationManager,
                                 CourseManager courseManager) {

        new LoginFrame(auth, studentManager, userFileManager, lecturers,
                sectionManager, registrationManager, courseManager)
                .setVisible(true);
    }

    // ===== Left (branding) =====

    private JPanel buildBrandPanel() {
        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setBackground(Theme.NAVY);
        left.setPreferredSize(new Dimension(340, 0));
        left.setBorder(new EmptyBorder(40, 35, 40, 35));

        JLabel logo = new JLabel("UNIVERSITY", SwingConstants.CENTER);
        JLabel logo2 = new JLabel("REGISTRATION", SwingConstants.CENTER);
        JLabel logo3 = new JLabel("SYSTEM", SwingConstants.CENTER);
        for (JLabel l : new JLabel[]{logo, logo2, logo3}) {
            l.setFont(new Font("Arial", Font.BOLD, 27));
            l.setForeground(Theme.WHITE);
            l.setAlignmentX(Component.CENTER_ALIGNMENT);
        }

        JLabel d1 = centeredLine("Manage your university");
        JLabel d2 = centeredLine("courses and registration");
        JLabel d3 = centeredLine("in one place.");

        left.add(Box.createVerticalGlue());
        left.add(logo);
        left.add(logo2);
        left.add(logo3);
        left.add(Box.createVerticalStrut(28));
        left.add(d1);
        left.add(d2);
        left.add(d3);
        left.add(Box.createVerticalGlue());
        return left;
    }

    private JLabel centeredLine(String text) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(Theme.FONT);
        l.setForeground(new Color(190, 205, 225));
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        l.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        return l;
    }

    // ===== Right (form) =====

    private JPanel buildLoginPanel() {
        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(Theme.BACKGROUND);

        Theme.RoundedPanel card = new Theme.RoundedPanel(24, Theme.WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(430, 450));
        card.setBorder(new EmptyBorder(40, 40, 30, 40));

        JLabel welcome = new JLabel("Welcome Back!");
        welcome.setFont(new Font("Arial", Font.BOLD, 27));
        welcome.setForeground(Theme.TEXT);
        welcome.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = Theme.hint("Please login to your account");
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(welcome);
        card.add(Box.createVerticalStrut(8));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(30));

        usernameField = Theme.textField(20);
        passwordField = Theme.passwordField(20);

        addLabeled(card, "Username", usernameField);
        card.add(Box.createVerticalStrut(18));
        addLabeled(card, "Password", passwordField);

        errorLabel = new JLabel(" ");
        errorLabel.setFont(Theme.FONT_SMALL_BOLD);
        errorLabel.setForeground(Theme.DANGER);
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(Box.createVerticalStrut(10));
        card.add(errorLabel);
        card.add(Box.createVerticalStrut(12));

        Theme.RoundedButton login = Theme.primary("LOGIN");
        login.setFont(new Font("Arial", Font.BOLD, 15));
        login.setAlignmentX(Component.LEFT_ALIGNMENT);
        login.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        login.setPreferredSize(new Dimension(350, 48));
        login.addActionListener(e -> login());
        card.add(login);

        JLabel footer = new JLabel("University Registration System", SwingConstants.CENTER);
        footer.setFont(Theme.FONT_SMALL);
        footer.setForeground(Theme.TEXT_SECONDARY);
        footer.setAlignmentX(Component.LEFT_ALIGNMENT);
        footer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        card.add(Box.createVerticalGlue());
        card.add(footer);

        right.add(card);
        getRootPane().setDefaultButton(login);
        return right;
    }

    private void addLabeled(JPanel card, String text, JTextField field) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.FONT_BOLD);
        label.setForeground(Theme.TEXT);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        field.setPreferredSize(new Dimension(350, 44));

        card.add(label);
        card.add(Box.createVerticalStrut(7));
        card.add(field);
    }

    // ===== Login logic =====

    private void login() {

        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please enter username and password.");
            return;
        }

        if (!auth.login(username, password)) {
            errorLabel.setText("Invalid username or password.");
            passwordField.setText("");
            return;
        }

        User user = auth.getCurrentUser();
        JFrame next;

        if (user.getRole() == Role.ADMIN) {

            next = new AdminFrame(auth, studentManager, userFileManager,
                    lecturers, sectionManager, registrationManager, courseManager);

        } else if (user instanceof Lecturer) {

            next = new LecturerFrame(auth, (Lecturer) user, sectionManager,
                    registrationManager, studentManager, userFileManager, lecturers,
                    courseManager);

        } else if (user instanceof Student) {

            next = new StudentFrame(studentManager, (Student) user,
                    sectionManager, registrationManager,
                    () -> {
                        auth.logout();
                        showLogin(auth, studentManager, userFileManager, lecturers,
                                sectionManager, registrationManager, courseManager);
                    });

        } else {
            auth.logout();
            errorLabel.setText("This user type does not have a dashboard yet.");
            return;
        }

        dispose();
        next.setVisible(true);
    }
}
