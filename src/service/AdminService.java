package service;

import manager.StudentManager;
import manager.AuthorizationManager;
import enums.Permission;
import enums.Role;
import model.Student;
import manager.CourseManager;
import model.Course;

public class AdminService {

    private StudentManager studentManager;
    private AuthorizationManager authorizationManager;
    private CourseManager courseManager;

    public AdminService(StudentManager studentManager, CourseManager courseManager, AuthorizationManager authorizationManager) {

        this.studentManager = studentManager;
        this.courseManager = courseManager;
        this.authorizationManager = authorizationManager;
    }

    private boolean isAdmin() {
        return authorizationManager.hasRole(Role.ADMIN) && authorizationManager.hasPermission(Permission.MANAGE_USERS);
    }

    public boolean updateStudent(String id, Student student) {

        if (!isAdmin()) {
            System.out.println("Access Denied: Admin only");
            return false;
        }

        return studentManager.updateStudent(id, student);
    }

    public boolean deleteStudent(String studentId) {
        if (!isAdmin()) {
            System.out.println("Access Denied: Admin only");
            return false;
        }
        return studentManager.deleteStudent(studentId);
    }

    public boolean addCourse(Course course) {
        if (!isAdmin() || !authorizationManager.hasPermission(Permission.MANAGE_COURSES)) {
            System.out.println("Access Denied: Admin only");
            return false;
        }
        return courseManager.addCourse(course);
    }

    public boolean updateCourse(String code, String newTitle, int newCreditHours) {

        if (!isAdmin() || !authorizationManager.hasPermission(Permission.MANAGE_COURSES)) {

            System.out.println("Access Denied: Admin only");
            return false;
        }

        return courseManager.updateCourse(code, newTitle, newCreditHours);
    }

    public boolean deleteCourse(String code) {
        if (!isAdmin() || !authorizationManager.hasPermission(Permission.MANAGE_COURSES)) {
            System.out.println("Access Denied: Admin only");
            return false;
        }
        return courseManager.deleteCourse(code);
    }


    public boolean addStudent(Student student) {

        if (!authorizationManager.hasRole(Role.ADMIN) || !authorizationManager.hasPermission(Permission.MANAGE_USERS)) {

            System.out.println("Access Denied: Admin only");
            return false;
        }

        return studentManager.addStudent(student);
    }
}
