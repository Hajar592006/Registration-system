package gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

import manager.AuthenticationManager;
import manager.RegistrationManager;
import manager.SectionManager;
import manager.StudentManager;
import service.UserFileManager;

import model.Lecturer;
import model.Section;
import model.Student;
import enums.Role;

public class UserManagementFrame extends JFrame {

    private final AuthenticationManager auth;
    private final StudentManager studentManager;
    private final UserFileManager userFileManager;
    private final List<Lecturer> lecturers;
    private final SectionManager sectionManager;         // optional (integrity checks)
    private final RegistrationManager registrationManager; // optional (integrity checks)

    private JTable studentTable;
    private JTable lecturerTable;
    private DefaultTableModel studentModel;
    private DefaultTableModel lecturerModel;

    public UserManagementFrame(AuthenticationManager auth,
                               StudentManager studentManager,
                               UserFileManager userFileManager,
                               List<Lecturer> lecturers) {
        this(auth, studentManager, userFileManager, lecturers, null, null);
    }

    public UserManagementFrame(AuthenticationManager auth,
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

        Theme.install();

        setTitle("User Management");
        setSize(1100, 700);
        setMinimumSize(new Dimension(960, 600));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        studentModel = readOnlyModel("ID", "Name", "Email", "Phone", "Username", "Major");
        lecturerModel = readOnlyModel("ID", "Name", "Email", "Phone", "Username",
                "Role", "Department", "Title");

        studentTable = new JTable(studentModel);
        lecturerTable = new JTable(lecturerModel);
        Theme.styleTable(studentTable);
        Theme.styleTable(lecturerTable);

        Theme.Tabs tabs = new Theme.Tabs();
        tabs.addTab("Students", studentPanel());
        tabs.addTab("Lecturers", lecturerPanel());

        JPanel body = Theme.body(new BorderLayout(0, 14));
        body.add(Theme.heading("Manage Users",
                "Add, update, search and delete students and lecturers"),
                BorderLayout.NORTH);
        body.add(tabs, BorderLayout.CENTER);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BACKGROUND);
        root.add(Theme.headerBar("User Management", null), BorderLayout.NORTH);
        root.add(body, BorderLayout.CENTER);
        setContentPane(root);

        Theme.refreshOnFocus(this, () -> {
            refreshStudents();
            refreshLecturers();
        });
        refreshStudents();
        refreshLecturers();
    }

    private DefaultTableModel readOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    // ===== Panels =====

    private JPanel studentPanel() {
        JPanel card = Theme.card(new BorderLayout(0, 12));
        card.add(Theme.scroll(studentTable), BorderLayout.CENTER);

        Theme.RoundedButton add = Theme.primary("Add Student");
        Theme.RoundedButton update = Theme.primary("Update Student");
        Theme.RoundedButton delete = Theme.danger("Delete Student");
        Theme.RoundedButton search = Theme.secondary("Search by ID");
        Theme.RoundedButton all = Theme.secondary("View All");

        add.addActionListener(e -> addStudent());
        update.addActionListener(e -> updateStudent());
        delete.addActionListener(e -> deleteStudent());
        search.addActionListener(e -> search(studentTable, studentModel, "Student"));
        all.addActionListener(e -> refreshStudents());

        card.add(buttonRow(add, update, delete, search, all), BorderLayout.SOUTH);
        return card;
    }

    private JPanel lecturerPanel() {
        JPanel card = Theme.card(new BorderLayout(0, 12));
        card.add(Theme.scroll(lecturerTable), BorderLayout.CENTER);

        Theme.RoundedButton add = Theme.primary("Add Lecturer");
        Theme.RoundedButton update = Theme.primary("Update Lecturer");
        Theme.RoundedButton delete = Theme.danger("Delete Lecturer");
        Theme.RoundedButton search = Theme.secondary("Search by ID");
        Theme.RoundedButton all = Theme.secondary("View All");

        add.addActionListener(e -> addLecturer());
        update.addActionListener(e -> updateLecturer());
        delete.addActionListener(e -> deleteLecturer());
        search.addActionListener(e -> search(lecturerTable, lecturerModel, "Lecturer"));
        all.addActionListener(e -> refreshLecturers());

        card.add(buttonRow(add, update, delete, search, all), BorderLayout.SOUTH);
        return card;
    }

    private JPanel buttonRow(JButton... buttons) {
        return Theme.row(false, buttons);
    }

    // ===== Students =====

    private void addStudent() {

        FormDialog dialog = new FormDialog(this, "Add Student", "Add");
        JTextField id = dialog.addText("Student ID", "");
        JTextField name = dialog.addText("Name", "");
        JTextField email = dialog.addText("Email", "");
        JTextField phone = dialog.addText("Phone", "");
        JTextField username = dialog.addText("Username", "");
        JPasswordField password = dialog.addPassword("Password", "");
        JTextField major = dialog.addText("Major", "");

        dialog.setValidator(() -> {
            if (anyEmpty(id, name, email, phone, username, major)
                    || password.getPassword().length == 0) {
                return "Please fill all fields.";
            }
            if (idExists(id.getText().trim())) {
                return "This ID already exists.";
            }
            if (usernameExists(username.getText().trim(), null)) {
                return "This username is already used.";
            }
            return null;
        });

        if (!dialog.showDialog()) {
            return;
        }

        Student student = new Student(
                id.getText().trim(), name.getText().trim(), email.getText().trim(),
                phone.getText().trim(), username.getText().trim(),
                new String(password.getPassword()), Role.STUDENT,
                major.getText().trim());

        if (studentManager.addStudent(student)) {
            auth.addUser(student);
            refreshStudents();
            Dialogs.success(this, "Student added successfully.");
        } else {
            Dialogs.error(this, "Could not add student.");
        }
    }

    /**
     * Updates the existing Student object in place so the authentication list and
     * the registrations keep pointing to the same, up to date object.
     */
    private void updateStudent() {

        int row = studentTable.getSelectedRow();
        if (row == -1) {
            Dialogs.error(this, "Please select a student first.");
            return;
        }

        String oldId = studentModel.getValueAt(row, 0).toString();
        Student student = studentManager.findStudentById(oldId);
        if (student == null) {
            Dialogs.error(this, "Student not found.");
            return;
        }

        FormDialog dialog = new FormDialog(this, "Update Student", "Save");
        JTextField id = dialog.addText("Student ID", student.getUserId());
        JTextField name = dialog.addText("Name", student.getName());
        JTextField email = dialog.addText("Email", student.getEmail());
        JTextField phone = dialog.addText("Phone", student.getPhone());
        JTextField username = dialog.addText("Username", student.getUsername());
        JPasswordField password = dialog.addPassword("Password", student.getPassword());
        JTextField major = dialog.addText("Major", student.getMajor());
        id.setEditable(false);

        dialog.setValidator(() -> {
            if (anyEmpty(name, email, phone, username, major)
                    || password.getPassword().length == 0) {
                return "Please fill all fields.";
            }
            if (usernameExists(username.getText().trim(), oldId)) {
                return "This username is already used.";
            }
            return null;
        });

        if (!dialog.showDialog()) {
            return;
        }

        student.updatePersonalInfo(
                name.getText().trim(), email.getText().trim(), phone.getText().trim(),
                username.getText().trim(), new String(password.getPassword()));
        student.setMajor(major.getText().trim());
        studentManager.WriteToFile();

        refreshStudents();
        Dialogs.success(this, "Student updated successfully.");
    }

    private void deleteStudent() {

        int row = studentTable.getSelectedRow();
        if (row == -1) {
            Dialogs.error(this, "Please select a student first.");
            return;
        }

        String id = studentModel.getValueAt(row, 0).toString();
        Student student = studentManager.findStudentById(id);
        if (student == null) {
            Dialogs.error(this, "Student not found.");
            return;
        }

        // Registrations of a deleted student would be lost at the next reload.
        if (registrationManager != null
                && !registrationManager.getStudentSections(student).isEmpty()) {
            Dialogs.error(this, "This student is registered in "
                    + registrationManager.getStudentSections(student).size()
                    + " section(s). Drop them first.");
            return;
        }

        if (!Dialogs.confirm(this, "Confirm Delete",
                "Are you sure you want to delete student " + id + "?")) {
            return;
        }

        if (studentManager.deleteStudent(id)) {
            auth.removeUser(id);
            refreshStudents();
            Dialogs.success(this, "Student deleted successfully.");
        } else {
            Dialogs.error(this, "Could not delete student.");
        }
    }

    private void refreshStudents() {
        int selected = studentTable.getSelectedRow();
        studentModel.setRowCount(0);

        for (Student s : studentManager.getStudents()) {
            studentModel.addRow(new Object[]{
                    s.getUserId(), s.getName(), s.getEmail(), s.getPhone(),
                    s.getUsername(), s.getMajor()});
        }

        if (selected >= 0 && selected < studentModel.getRowCount()) {
            studentTable.setRowSelectionInterval(selected, selected);
        }
    }

    // ===== Lecturers =====

    private void addLecturer() {

        FormDialog dialog = new FormDialog(this, "Add Lecturer", "Add");
        JTextField id = dialog.addText("Lecturer ID", "");
        JTextField name = dialog.addText("Name", "");
        JTextField email = dialog.addText("Email", "");
        JTextField phone = dialog.addText("Phone", "");
        JTextField username = dialog.addText("Username", "");
        JPasswordField password = dialog.addPassword("Password", "");
        JComboBox<Role> role = dialog.addCombo("Role",
                new Role[]{Role.DOCTOR, Role.TEACHING_ASSISTANT}, Role.DOCTOR);
        JTextField department = dialog.addText("Department", "");
        JTextField title = dialog.addText("Title", "");

        dialog.setValidator(() -> {
            if (anyEmpty(id, name, email, phone, username, department, title)
                    || password.getPassword().length == 0) {
                return "Please fill all fields.";
            }
            if (idExists(id.getText().trim())) {
                return "This ID already exists.";
            }
            if (usernameExists(username.getText().trim(), null)) {
                return "This username is already used.";
            }
            return null;
        });

        if (!dialog.showDialog()) {
            return;
        }

        Lecturer lecturer = new Lecturer(
                id.getText().trim(), name.getText().trim(), email.getText().trim(),
                phone.getText().trim(), username.getText().trim(),
                new String(password.getPassword()), (Role) role.getSelectedItem(),
                department.getText().trim(), title.getText().trim());

        lecturers.add(lecturer);
        userFileManager.saveLecturers(lecturers);
        auth.addUser(lecturer);

        refreshLecturers();
        Dialogs.success(this, "Lecturer added successfully.");
    }

    /** In place update (the role is fixed once the lecturer is created). */
    private void updateLecturer() {

        int row = lecturerTable.getSelectedRow();
        if (row == -1) {
            Dialogs.error(this, "Please select a lecturer first.");
            return;
        }

        String oldId = lecturerModel.getValueAt(row, 0).toString();
        Lecturer lecturer = findLecturer(oldId);
        if (lecturer == null) {
            Dialogs.error(this, "Lecturer not found.");
            return;
        }

        FormDialog dialog = new FormDialog(this, "Update Lecturer", "Save");
        JTextField id = dialog.addText("Lecturer ID", lecturer.getUserId());
        JTextField name = dialog.addText("Name", lecturer.getName());
        JTextField email = dialog.addText("Email", lecturer.getEmail());
        JTextField phone = dialog.addText("Phone", lecturer.getPhone());
        JTextField username = dialog.addText("Username", lecturer.getUsername());
        JPasswordField password = dialog.addPassword("Password", lecturer.getPassword());
        JComboBox<Role> role = dialog.addCombo("Role",
                new Role[]{Role.DOCTOR, Role.TEACHING_ASSISTANT}, lecturer.getRole());
        JTextField department = dialog.addText("Department", lecturer.getDepartment());
        JTextField title = dialog.addText("Title", lecturer.getTitle());
        id.setEditable(false);
        role.setEnabled(false);

        dialog.setValidator(() -> {
            if (anyEmpty(name, email, phone, username, department, title)
                    || password.getPassword().length == 0) {
                return "Please fill all fields.";
            }
            if (usernameExists(username.getText().trim(), oldId)) {
                return "This username is already used.";
            }
            return null;
        });

        if (!dialog.showDialog()) {
            return;
        }

        lecturer.updatePersonalInfo(
                name.getText().trim(), email.getText().trim(), phone.getText().trim(),
                username.getText().trim(), new String(password.getPassword()));
        lecturer.setDepartment(department.getText().trim());
        lecturer.setTitle(title.getText().trim());
        userFileManager.saveLecturers(lecturers);

        refreshLecturers();
        Dialogs.success(this, "Lecturer updated successfully.");
    }

    private void deleteLecturer() {

        int row = lecturerTable.getSelectedRow();
        if (row == -1) {
            Dialogs.error(this, "Please select a lecturer first.");
            return;
        }

        String id = lecturerModel.getValueAt(row, 0).toString();
        Lecturer lecturer = findLecturer(id);
        if (lecturer == null) {
            Dialogs.error(this, "Lecturer not found.");
            return;
        }

        // Sections of a deleted lecturer would be lost at the next reload.
        if (sectionManager != null) {
            for (Section s : sectionManager.getAllSections()) {
                if (s.getLecturer() != null && s.getLecturer().getUserId().equals(id)) {
                    Dialogs.error(this, "This lecturer teaches section "
                            + s.getSectionId() + ". Reassign or delete that section first.");
                    return;
                }
            }
        }

        if (!Dialogs.confirm(this, "Confirm Delete",
                "Are you sure you want to delete lecturer " + id + "?")) {
            return;
        }

        lecturers.remove(lecturer);
        userFileManager.saveLecturers(lecturers);
        auth.removeUser(id);

        refreshLecturers();
        Dialogs.success(this, "Lecturer deleted successfully.");
    }

    private void refreshLecturers() {
        int selected = lecturerTable.getSelectedRow();
        lecturerModel.setRowCount(0);

        for (Lecturer l : lecturers) {
            lecturerModel.addRow(new Object[]{
                    l.getUserId(), l.getName(), l.getEmail(), l.getPhone(),
                    l.getUsername(), l.getRole(), l.getDepartment(), l.getTitle()});
        }

        if (selected >= 0 && selected < lecturerModel.getRowCount()) {
            lecturerTable.setRowSelectionInterval(selected, selected);
        }
    }

    // ===== Helpers =====

    private void search(JTable table, DefaultTableModel model, String what) {

        String id = Dialogs.input(this, "Search", "Enter " + what + " ID:");
        if (id == null || id.isEmpty()) {
            return;
        }

        for (int i = 0; i < model.getRowCount(); i++) {
            if (model.getValueAt(i, 0).toString().equalsIgnoreCase(id)) {
                table.setRowSelectionInterval(i, i);
                table.scrollRectToVisible(table.getCellRect(i, 0, true));
                return;
            }
        }

        Dialogs.error(this, what + " not found.");
    }

    private Lecturer findLecturer(String id) {
        for (Lecturer l : lecturers) {
            if (l.getUserId().equals(id)) {
                return l;
            }
        }
        return null;
    }

    /** IDs must be unique across students and lecturers. */
    private boolean idExists(String id) {
        return studentManager.findStudentById(id) != null || findLecturer(id) != null;
    }

    /** Usernames must be unique (the login picks the first match). */
    private boolean usernameExists(String username, String ignoreId) {
        for (Student s : studentManager.getStudents()) {
            if (s.getUsername().equals(username) && !s.getUserId().equals(ignoreId)) {
                return true;
            }
        }
        for (Lecturer l : lecturers) {
            if (l.getUsername().equals(username) && !l.getUserId().equals(ignoreId)) {
                return true;
            }
        }
        return false;
    }

    private boolean anyEmpty(JTextField... fields) {
        for (JTextField f : fields) {
            if (f.getText().trim().isEmpty()) {
                return true;
            }
        }
        return false;
    }
}
