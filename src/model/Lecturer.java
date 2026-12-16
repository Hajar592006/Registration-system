package model;
import enums.Role;
import enums.Permission;
import java.util.List;

public class Lecturer extends User {
    private String department;
    private String title;

    public Lecturer(String userId, String name, String email, String phone,
                    String username, String password, Role role,
                    String department, String title) {
        super(userId, name, email, phone, username, password, role);
        this.department = department;
        this.title = title;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }


    @Override
    public List<Permission> getPermissions() {
        return List.of(Permission.VIEW_ASSIGNED_COURSES, Permission.VIEW_ASSIGNED_SECTIONS,
                Permission.VIEW_STUDENTS, Permission.VIEW_ENROLLMENT, Permission.VIEW_SCHEDULE);
    }
}
