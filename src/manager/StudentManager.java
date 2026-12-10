package manager;

import model.Student;

import enums.Role;


import java.io.*;
import java.util.List;
import java.util.ArrayList;


public class StudentManager {
    public static final String FILENAME = "student.txt";
    private List<Student> students;

    public StudentManager() {

        students = new ArrayList<>();
    }

    public boolean addStudent(Student student) {
        if (student == null || findStudentById((student.getUserId())) != null) {
            return false;
        }
        students.add(student);
        return true;
    }

    public Student findStudentById(String id) {
        for (Student s : students) {
            if (s.getUserId().equals(id)) {
                return s;
            }

        }
        return null;

    }

    public boolean deleteStudent(String id) {
        if (findStudentById(id) != null) {
            Student target = findStudentById(id);
            students.remove(target);
            return true;
        }
        return false;
    }

    public boolean updateStudent(String id, Student updateStudent) {
        if (updateStudent == null) {
            return false;
        }
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getUserId().equals(id)) {
                students.set(i, updateStudent);
                return true;

            }
        }
        return false;
    }


    public List<Student> getStudents() {

        return students;
    }

    public void WriteToFile() {
        try (BufferedWriter write = new BufferedWriter(new FileWriter(FILENAME))) {
            for (Student s : students) {
                write.write(s.getUserId() + "|" + s.getName() + "|" + s.getEmail() + "|" + s.getPhone() + "|" + s.getUsername() + "|" + s.getPassword() + "|" + s.getRole() + "|" + s.getMajor());
                write.newLine();
            }

        } catch (IOException e) {
            System.out.println("Error saving students: " + e.getMessage());
        }
    }

    public void ReadToFile() {
        try (BufferedReader read = new BufferedReader(new FileReader(FILENAME))) {
            String line;
            students.clear();
            while ((line = read.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 8) {
                    students.add(new Student(parts[0], parts[1], parts[2], parts[3], parts[4], parts[5], Role.valueOf(parts[6]), parts[7]));
                }
            }
        } catch (Exception e) {
            System.out.println("Error saving students: " + e.getMessage());
        }
    }
}