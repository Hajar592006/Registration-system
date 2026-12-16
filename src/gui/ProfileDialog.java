package gui;

import javax.swing.*;
import java.awt.Component;
import java.util.List;
import manager.AuthenticationManager;
import manager.StudentManager;
import model.User;
import model.Admin;
import model.Student;
import model.Lecturer;
import service.UserFileManager;

public class ProfileDialog {

    public static boolean edit(Component parent, AuthenticationManager auth,
                               StudentManager studentManager, UserFileManager userFileManager,
                               List<Lecturer> lecturers) {
        User user = auth.getCurrentUser();
        if (user == null) {
            return false;
        }

        FormDialog dialog = new FormDialog(parent, "Edit Profile", "Save");
        JTextField id = dialog.addText("ID", user.getUserId());
        id.setEditable(false);
        JTextField name = dialog.addText("Name", user.getName());
        JTextField email = dialog.addText("Email", user.getEmail());
        JTextField phone = dialog.addText("Phone", user.getPhone());
        JTextField username = dialog.addText("Username", user.getUsername());
        JPasswordField password = dialog.addPassword("New Password (optional)", "");
        dialog.setValidator(() -> {
            if (name.getText().isBlank() || email.getText().isBlank()
                    || phone.getText().isBlank() || username.getText().isBlank()) {
                return "Please fill all fields.";
            }
            if (auth.isUsernameTaken(username.getText().trim(), user.getUserId())) {
                return "This username is already used.";
            }
            return null;
        });

        if (!dialog.showDialog()) {
            return false;
        }

        String newPassword = new String(password.getPassword());
        user.updatePersonalInfo(name.getText().trim(), email.getText().trim(),
                phone.getText().trim(), username.getText().trim(),
                newPassword.isEmpty() ? user.getPassword() : newPassword);
        if (user instanceof Student) {
            studentManager.WriteToFile();
        } else if (user instanceof Lecturer) {
            userFileManager.saveLecturers(lecturers);
        } else if (user instanceof Admin) {
            userFileManager.saveAdmins(auth.getAdmins());
        }
        Dialogs.success(parent, "Profile updated successfully.");
        return true;
    }
}
