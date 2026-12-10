package app;

import model.User;
import model.Admin;
import model.Lecturer;
import model.Student;

import manager.StudentManager;
import manager.AuthenticationManager;

import service.UserFileManager;

import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        StudentManager studentManager = new StudentManager();
        studentManager.ReadToFile();

        UserFileManager userFileManager = new UserFileManager();

        List<Admin> admins = userFileManager.loadAdmins();
        List<Lecturer> lecturers = userFileManager.loadLecturers();


        List<User> users = new ArrayList<>();

        users.addAll(admins);
        users.addAll(lecturers);
        users.addAll(studentManager.getStudents());


        AuthenticationManager auth = new AuthenticationManager(users);

        System.out.println("SYSTEM STARTED");

        System.out.println("Admins loaded: " + admins.size());
        System.out.println("Lecturers loaded: " + lecturers.size());
        System.out.println("Students loaded: " + studentManager.getStudents().size());

        System.out.println("Total users: " + users.size());


        System.out.println("\nADMIN LOGIN TEST");

        if (!admins.isEmpty()) {
            Admin admin = admins.get(0);

            boolean adminLogin = auth.login(admin.getUsername(), admin.getPassword());

            System.out.println("Admin Login: " + adminLogin);
            auth.logout();
        } else {
            System.out.println("No Admin found!");
        }


        System.out.println("\nLECTURER LOGIN TEST");

        if (!lecturers.isEmpty()) {
            Lecturer lecturer = lecturers.get(0);

            boolean lecturerLogin = auth.login(lecturer.getUsername(), lecturer.getPassword());

            System.out.println("Lecturer Login: " + lecturerLogin);
            auth.logout();
        } else {
            System.out.println("No Lecturer found!");
        }


        System.out.println("\nSTUDENT LOGIN TEST");

        List<Student> students = studentManager.getStudents();

        if (!students.isEmpty()) {
            Student student = students.get(0);

            boolean studentLogin = auth.login(student.getUsername(), student.getPassword());

            System.out.println("Student Login: " + studentLogin);
            auth.logout();
        } else {
            System.out.println("No Student found!");
        }

        System.out.println("\nSYSTEM READY");
    }
}
