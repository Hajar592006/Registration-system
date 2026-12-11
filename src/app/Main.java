package app;

import javax.swing.SwingUtilities;

import model.User;
import model.Admin;
import model.Lecturer;

import manager.StudentManager;
import manager.AuthenticationManager;

import service.UserFileManager;
import gui.LoginFrame;

import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        StudentManager studentManager = new StudentManager();

        UserFileManager userFileManager = new UserFileManager();

        List<Admin> admins = userFileManager.loadAdmins();
        List<Lecturer> lecturers = userFileManager.loadLecturers();

        List<User> users = new ArrayList<>();

        users.addAll(admins);
        users.addAll(lecturers);
        users.addAll(studentManager.getStudents());

        AuthenticationManager auth = new AuthenticationManager(users);

        SwingUtilities.invokeLater(() -> {
            LoginFrame frame = new LoginFrame(
                    auth,
                    studentManager,
                    userFileManager,
                    lecturers
            );

            frame.setVisible(true);
        });
    }
}