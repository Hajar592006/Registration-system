
package app;

import javax.swing.SwingUtilities;

import model.User;
import model.Admin;
import model.Lecturer;

import manager.StudentManager;
import manager.AuthenticationManager;
import manager.CourseManager;
import manager.SectionManager;
import manager.RegistrationManager;

import service.UserFileManager;
import gui.LoginFrame;

import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        StudentManager studentManager =
                new StudentManager();

        UserFileManager userFileManager =
                new UserFileManager();

        List<Admin> admins =
                userFileManager.loadAdmins();

        List<Lecturer> lecturers =
                userFileManager.loadLecturers();

        CourseManager courseManager =
                new CourseManager();

        SectionManager sectionManager =
                new SectionManager(courseManager, lecturers);

        RegistrationManager registrationManager =
                new RegistrationManager();
        registrationManager.loadFromFile(
                studentManager,
                sectionManager
        );

        List<User> users = new ArrayList<>();

        users.addAll(admins);
        users.addAll(lecturers);
        users.addAll(studentManager.getStudents());

        AuthenticationManager auth =
                new AuthenticationManager(users);

        SwingUtilities.invokeLater(() -> {

            LoginFrame frame = new LoginFrame(
                    auth,
                    studentManager,
                    userFileManager,
                    lecturers,
                    sectionManager,
                    registrationManager,
                    courseManager
            );

            frame.setVisible(true);
        });
    }
}
