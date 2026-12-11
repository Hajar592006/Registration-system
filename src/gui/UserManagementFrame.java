package gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

import manager.AuthenticationManager;
import manager.StudentManager;
import service.UserFileManager;

import model.Student;
import model.Lecturer;
import enums.Role;

public class UserManagementFrame extends JFrame {

    private AuthenticationManager auth;
    private StudentManager studentManager;
    private UserFileManager userFileManager;
    private List<Lecturer> lecturers;

    private JTable studentTable;
    private JTable lecturerTable;

    private DefaultTableModel studentModel;
    private DefaultTableModel lecturerModel;

    private final Color NAVY = new Color(25, 38, 60);
    private final Color BLUE = new Color(55, 105, 180);
    private final Color BACKGROUND = new Color(244, 247, 252);
    private final Color TEXT = new Color(35, 48, 68);

    public UserManagementFrame(
            AuthenticationManager auth,
            StudentManager studentManager,
            UserFileManager userFileManager,
            List<Lecturer> lecturers) {

        this.auth = auth;
        this.studentManager = studentManager;
        this.userFileManager = userFileManager;
        this.lecturers = lecturers;

        setTitle("User Management");
        setSize(1050, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JTabbedPane tabs = new JTabbedPane();

        studentModel = new DefaultTableModel(
                new String[]{"ID", "Name", "Email", "Phone",
                        "Username", "Major"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        lecturerModel = new DefaultTableModel(
                new String[]{"ID", "Name", "Email", "Phone",
                        "Username", "Role", "Department", "Title"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        studentTable = new JTable(studentModel);
        lecturerTable = new JTable(lecturerModel);

        styleTable(studentTable);
        styleTable(lecturerTable);

        tabs.addTab("Students", createStudentPanel());
        tabs.addTab("Lecturers", createLecturerPanel());

        add(tabs);

        refreshStudents();
        refreshLecturers();
    }

    // ================= TABLE STYLE =================

    private void styleTable(JTable table) {

        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.setRowHeight(30);
        table.setSelectionBackground(new Color(222, 235, 255));
        table.setSelectionForeground(TEXT);

        table.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 13));

        table.getTableHeader().setBackground(NAVY);
        table.getTableHeader().setForeground(Color.WHITE);
    }

    // ================= STUDENT PANEL =================

    private JPanel createStudentPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 15));
        panel.setBackground(BACKGROUND);
        panel.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Manage Students");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(TEXT);

        panel.add(title, BorderLayout.NORTH);

        panel.add(new JScrollPane(studentTable), BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.setBackground(BACKGROUND);

        JButton add = createButton("Add Student");
        JButton update = createButton("Update Student");
        JButton delete = createButton("Delete Student");
        JButton search = createButton("Search by ID");
        JButton refresh = createButton("View All");

        buttons.add(add);
        buttons.add(update);
        buttons.add(delete);
        buttons.add(search);
        buttons.add(refresh);

        panel.add(buttons, BorderLayout.SOUTH);

        add.addActionListener(e -> addStudent());
        update.addActionListener(e -> updateStudent());
        delete.addActionListener(e -> deleteStudent());
        search.addActionListener(e -> searchStudent());
        refresh.addActionListener(e -> refreshStudents());

        return panel;
    }

    // ================= LECTURER PANEL =================

    private JPanel createLecturerPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 15));
        panel.setBackground(BACKGROUND);
        panel.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Manage Lecturers");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(TEXT);

        panel.add(title, BorderLayout.NORTH);

        panel.add(new JScrollPane(lecturerTable), BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.setBackground(BACKGROUND);

        JButton add = createButton("Add Lecturer");
        JButton update = createButton("Update Lecturer");
        JButton delete = createButton("Delete Lecturer");
        JButton search = createButton("Search by ID");
        JButton refresh = createButton("View All");

        buttons.add(add);
        buttons.add(update);
        buttons.add(delete);
        buttons.add(search);
        buttons.add(refresh);

        panel.add(buttons, BorderLayout.SOUTH);

        add.addActionListener(e -> addLecturer());
        update.addActionListener(e -> updateLecturer());
        delete.addActionListener(e -> deleteLecturer());
        search.addActionListener(e -> searchLecturer());
        refresh.addActionListener(e -> refreshLecturers());

        return panel;
    }

    // ================= BUTTON STYLE =================

    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(BLUE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    // ================= STUDENT OPERATIONS =================

    private void addStudent() {

        JTextField id = new JTextField();
        JTextField name = new JTextField();
        JTextField email = new JTextField();
        JTextField phone = new JTextField();
        JTextField username = new JTextField();
        JTextField password = new JTextField();
        JTextField major = new JTextField();

        Object[] fields = {
                "Student ID:", id,
                "Name:", name,
                "Email:", email,
                "Phone:", phone,
                "Username:", username,
                "Password:", password,
                "Major:", major
        };

        int result = JOptionPane.showConfirmDialog(
                this, fields, "Add Student",
                JOptionPane.OK_CANCEL_OPTION);

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        if (isEmpty(id, name, email, phone,
                username, password, major)) {
            showError("Please fill all fields.");
            return;
        }

        if (findStudent(id.getText().trim()) != null
                || findLecturer(id.getText().trim()) != null) {
            showError("This ID already exists.");
            return;
        }

        Student student = new Student(
                id.getText().trim(),
                name.getText().trim(),
                email.getText().trim(),
                phone.getText().trim(),
                username.getText().trim(),
                password.getText(),
                Role.STUDENT,
                major.getText().trim()
        );

        if (studentManager.addStudent(student)) {
            auth.addUser(student);
            refreshStudents();
            showSuccess("Student added successfully.");
        } else {
            showError("Could not add student.");
        }
    }

    private void updateStudent() {

        int row = studentTable.getSelectedRow();

        if (row == -1) {
            showError("Please select a student first.");
            return;
        }

        String oldId = studentModel.getValueAt(row, 0).toString();
        Student oldStudent = findStudent(oldId);

        if (oldStudent == null) {
            showError("Student not found.");
            return;
        }

        JTextField id = new JTextField(oldStudent.getUserId());
        JTextField name = new JTextField(oldStudent.getName());
        JTextField email = new JTextField(oldStudent.getEmail());
        JTextField phone = new JTextField(oldStudent.getPhone());
        JTextField username = new JTextField(oldStudent.getUsername());
        JTextField password = new JTextField(oldStudent.getPassword());
        JTextField major = new JTextField(oldStudent.getMajor());

        id.setEditable(false);

        Object[] fields = {
                "Student ID:", id,
                "Name:", name,
                "Email:", email,
                "Phone:", phone,
                "Username:", username,
                "Password:", password,
                "Major:", major
        };

        int result = JOptionPane.showConfirmDialog(
                this, fields, "Update Student",
                JOptionPane.OK_CANCEL_OPTION);

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        if (isEmpty(name, email, phone, username, password, major)) {
            showError("Please fill all fields.");
            return;
        }

        Student updated = new Student(
                oldId,
                name.getText().trim(),
                email.getText().trim(),
                phone.getText().trim(),
                username.getText().trim(),
                password.getText(),
                Role.STUDENT,
                major.getText().trim()
        );

        if (studentManager.updateStudent(oldId, updated)) {
            auth.updateUser(oldId, updated);
            refreshStudents();
            showSuccess("Student updated successfully.");
        } else {
            showError("Could not update student.");
        }
    }

    private void deleteStudent() {

        int row = studentTable.getSelectedRow();

        if (row == -1) {
            showError("Please select a student first.");
            return;
        }

        String id = studentModel.getValueAt(row, 0).toString();

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this student?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {

            if (studentManager.deleteStudent(id)) {
                auth.removeUser(id);
                refreshStudents();
                showSuccess("Student deleted successfully.");
            } else {
                showError("Could not delete student.");
            }
        }
    }

    private void searchStudent() {

        String id = JOptionPane.showInputDialog(
                this, "Enter Student ID:");

        if (id == null || id.trim().isEmpty()) {
            return;
        }

        for (int i = 0; i < studentModel.getRowCount(); i++) {
            if (studentModel.getValueAt(i, 0)
                    .toString().equalsIgnoreCase(id.trim())) {

                studentTable.setRowSelectionInterval(i, i);
                studentTable.scrollRectToVisible(
                        studentTable.getCellRect(i, 0, true));
                return;
            }
        }

        showError("Student not found.");
    }

    private void refreshStudents() {

        studentModel.setRowCount(0);

        for (Student s : studentManager.getStudents()) {
            studentModel.addRow(new Object[]{
                    s.getUserId(),
                    s.getName(),
                    s.getEmail(),
                    s.getPhone(),
                    s.getUsername(),
                    s.getMajor()
            });
        }
    }

    // ================= LECTURER OPERATIONS =================

    private void addLecturer() {

        JTextField id = new JTextField();
        JTextField name = new JTextField();
        JTextField email = new JTextField();
        JTextField phone = new JTextField();
        JTextField username = new JTextField();
        JTextField password = new JTextField();
        JTextField department = new JTextField();
        JTextField title = new JTextField();

        JComboBox<Role> role = new JComboBox<>(
                new Role[]{
                        Role.DOCTOR,
                        Role.TEACHING_ASSISTANT
                });

        Object[] fields = {
                "Lecturer ID:", id,
                "Name:", name,
                "Email:", email,
                "Phone:", phone,
                "Username:", username,
                "Password:", password,
                "Role:", role,
                "Department:", department,
                "Title:", title
        };

        int result = JOptionPane.showConfirmDialog(
                this, fields, "Add Lecturer",
                JOptionPane.OK_CANCEL_OPTION);

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        if (isEmpty(id, name, email, phone, username,
                password, department, title)) {
            showError("Please fill all fields.");
            return;
        }

        if (findStudent(id.getText().trim()) != null
                || findLecturer(id.getText().trim()) != null) {
            showError("This ID already exists.");
            return;
        }

        Lecturer lecturer = new Lecturer(
                id.getText().trim(),
                name.getText().trim(),
                email.getText().trim(),
                phone.getText().trim(),
                username.getText().trim(),
                password.getText(),
                (Role) role.getSelectedItem(),
                department.getText().trim(),
                title.getText().trim()
        );

        lecturers.add(lecturer);
        userFileManager.saveLecturers(lecturers);
        auth.addUser(lecturer);

        refreshLecturers();
        showSuccess("Lecturer added successfully.");
    }

    private void updateLecturer() {

        int row = lecturerTable.getSelectedRow();

        if (row == -1) {
            showError("Please select a lecturer first.");
            return;
        }

        String oldId = lecturerModel.getValueAt(row, 0).toString();
        Lecturer old = findLecturer(oldId);

        if (old == null) {
            showError("Lecturer not found.");
            return;
        }

        JTextField id = new JTextField(old.getUserId());
        JTextField name = new JTextField(old.getName());
        JTextField email = new JTextField(old.getEmail());
        JTextField phone = new JTextField(old.getPhone());
        JTextField username = new JTextField(old.getUsername());
        JTextField password = new JTextField(old.getPassword());
        JTextField department = new JTextField(old.getDepartment());
        JTextField title = new JTextField(old.getTitle());

        JComboBox<Role> role = new JComboBox<>(
                new Role[]{
                        Role.DOCTOR,
                        Role.TEACHING_ASSISTANT
                });

        role.setSelectedItem(old.getRole());
        id.setEditable(false);

        Object[] fields = {
                "Lecturer ID:", id,
                "Name:", name,
                "Email:", email,
                "Phone:", phone,
                "Username:", username,
                "Password:", password,
                "Role:", role,
                "Department:", department,
                "Title:", title
        };

        int result = JOptionPane.showConfirmDialog(
                this, fields, "Update Lecturer",
                JOptionPane.OK_CANCEL_OPTION);

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        if (isEmpty(name, email, phone, username,
                password, department, title)) {
            showError("Please fill all fields.");
            return;
        }

        Lecturer updated = new Lecturer(
                oldId,
                name.getText().trim(),
                email.getText().trim(),
                phone.getText().trim(),
                username.getText().trim(),
                password.getText(),
                (Role) role.getSelectedItem(),
                department.getText().trim(),
                title.getText().trim()
        );

        int index = lecturers.indexOf(old);
        lecturers.set(index, updated);

        userFileManager.saveLecturers(lecturers);
        auth.updateUser(oldId, updated);

        refreshLecturers();
        showSuccess("Lecturer updated successfully.");
    }

    private void deleteLecturer() {

        int row = lecturerTable.getSelectedRow();

        if (row == -1) {
            showError("Please select a lecturer first.");
            return;
        }

        String id = lecturerModel.getValueAt(row, 0).toString();

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this lecturer?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {

            Lecturer lecturer = findLecturer(id);

            if (lecturer != null) {
                lecturers.remove(lecturer);
                userFileManager.saveLecturers(lecturers);
                auth.removeUser(id);

                refreshLecturers();
                showSuccess("Lecturer deleted successfully.");
            }
        }
    }

    private void searchLecturer() {

        String id = JOptionPane.showInputDialog(
                this, "Enter Lecturer ID:");

        if (id == null || id.trim().isEmpty()) {
            return;
        }

        for (int i = 0; i < lecturerModel.getRowCount(); i++) {
            if (lecturerModel.getValueAt(i, 0)
                    .toString().equalsIgnoreCase(id.trim())) {

                lecturerTable.setRowSelectionInterval(i, i);
                lecturerTable.scrollRectToVisible(
                        lecturerTable.getCellRect(i, 0, true));
                return;
            }
        }

        showError("Lecturer not found.");
    }

    private void refreshLecturers() {

        lecturerModel.setRowCount(0);

        for (Lecturer l : lecturers) {
            lecturerModel.addRow(new Object[]{
                    l.getUserId(),
                    l.getName(),
                    l.getEmail(),
                    l.getPhone(),
                    l.getUsername(),
                    l.getRole(),
                    l.getDepartment(),
                    l.getTitle()
            });
        }
    }

    // ================= HELPER METHODS =================

    private Student findStudent(String id) {

        for (Student s : studentManager.getStudents()) {
            if (s.getUserId().equals(id)) {
                return s;
            }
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

    private boolean isEmpty(JTextField... fields) {

        for (JTextField field : fields) {
            if (field.getText().trim().isEmpty()) {
                return true;
            }
        }

        return false;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this, message, "Error",
                JOptionPane.ERROR_MESSAGE);
    }

    private void showSuccess(String message) {
        JOptionPane.showMessageDialog(
                this, message, "Success",
                JOptionPane.INFORMATION_MESSAGE);
    }
}