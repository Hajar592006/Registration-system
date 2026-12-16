package service;

import model.Admin;
import model.Lecturer;
import enums.Role;

import java.util.ArrayList;
import java.util.List;

public class UserFileManager {

    private FileManager fileManager;

    private static final String ADMIN_FILE = DataFiles.ADMINS;
    private static final String LECTURER_FILE = DataFiles.LECTURERS;

    public UserFileManager() {
        fileManager = new FileManager();
    }

    public void saveAdmins(List<Admin> admins) {

        List<String> lines = new ArrayList<>();

        for (Admin admin : admins) {
            String line = admin.getUserId() + "|" + admin.getName() + "|" + admin.getEmail() + "|" + admin.getPhone() + "|" + admin.getUsername() + "|" + admin.getPassword();

            lines.add(line);
        }

        fileManager.writeToFile(ADMIN_FILE, lines);
    }


    public List<Admin> loadAdmins() {

        List<Admin> admins = new ArrayList<>();
        List<String> lines = fileManager.readFromFile(ADMIN_FILE);

        for (String line : lines) {
            String[] parts = line.split("\\|", -1);

            if (parts.length == 6) {
                Admin admin = new Admin(parts[0], parts[1], parts[2], parts[3], parts[4], parts[5]);

                admins.add(admin);
            }
        }

        return admins;
    }


    public void saveLecturers(List<Lecturer> lecturers) {

        List<String> lines = new ArrayList<>();

        for (Lecturer lecturer : lecturers) {
            String line = lecturer.getUserId() + "|" + lecturer.getName() + "|" + lecturer.getEmail() + "|" + lecturer.getPhone() + "|" + lecturer.getUsername() + "|" + lecturer.getPassword() + "|" + lecturer.getRole() + "|" + lecturer.getDepartment() + "|" + lecturer.getTitle();

            lines.add(line);
        }

        fileManager.writeToFile(LECTURER_FILE, lines);
    }


    public List<Lecturer> loadLecturers() {

        List<Lecturer> lecturers = new ArrayList<>();
        List<String> lines = fileManager.readFromFile(LECTURER_FILE);

        for (String line : lines) {
            String[] parts = line.split("\\|", -1);

            if (parts.length == 9) {
                try {
                    Lecturer lecturer = new Lecturer(parts[0], parts[1], parts[2], parts[3], parts[4], parts[5], Role.valueOf(parts[6]), parts[7], parts[8]);

                    lecturers.add(lecturer);

                } catch (IllegalArgumentException e) {
                    System.out.println("Invalid lecturer role: " + parts[6]);
                }
            }
        }

        return lecturers;
    }
}
