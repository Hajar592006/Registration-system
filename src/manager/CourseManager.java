package manager;

import model.Course;

import java.io.BufferedWriter;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CourseManager {

    private static final String FILE_NAME = "Courses.txt";

    private List<Course> courses = new ArrayList<>();

    public CourseManager() {
        loadFromFile();
    }


    public boolean addCourse(Course course) {

        if (course == null || findByCode(course.getCode()) != null) {
            return false;
        }

        courses.add(course);
        saveToFile();

        return true;
    }

    public boolean updateCourse(String code, String newTitle, int newCreditHours) {

        Course c = findByCode(code);

        if (c == null) {
            return false;
        }

        if (newTitle != null && !newTitle.isBlank()) {
            c.setTitle(newTitle);
        }

        c.setCreditHours(newCreditHours);

        saveToFile();

        return true;
    }

    public boolean deleteCourse(String code) {

        if (code == null) {
            return false;
        }

        boolean removed = courses.removeIf(c -> c.getCode().equalsIgnoreCase(code));

        if (removed) {
            saveToFile();
        }

        return removed;
    }

    public Course findByCode(String code) {

        if (code == null) {
            return null;
        }

        for (Course c : courses) {

            if (c.getCode().equalsIgnoreCase(code)) {
                return c;
            }
        }

        return null;
    }

    public List<Course> searchByTitle(String title) {

        List<Course> result = new ArrayList<>();

        if (title == null) {
            return result;
        }

        for (Course c : courses) {

            if (c.getTitle().toLowerCase().contains(title.toLowerCase())) {

                result.add(c);
            }
        }

        return result;
    }

    // Get All Courses
    public List<Course> getAllCourses() {
        return courses;
    }

    // Save Courses To File
    public void saveToFile() {

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME))) {

            for (Course c : courses) {

                writer.write(c.toFileRecord());
                writer.newLine();
            }

        } catch (IOException e) {

            System.out.println("Error Saving Courses: " + e.getMessage());
        }
    }

    // Load Courses From File
    public void loadFromFile() {

        courses.clear();

        File file = new File(FILE_NAME);

        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] parts = line.split("\\|");

                if (parts.length == 3) {

                    try {

                        String code = parts[0];
                        String title = parts[1];
                        int creditHours = Integer.parseInt(parts[2]);

                        Course course = new Course(code, title, creditHours);

                        courses.add(course);

                    } catch (NumberFormatException e) {

                        System.out.println("Invalid credit hours in file: " + line);
                    }
                }
            }

        } catch (IOException e) {

            System.out.println("Error Loading Courses: " + e.getMessage());
        }
    }
}
