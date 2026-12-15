package model;

import java.util.ArrayList;
import java.util.List;

import enums.Role;
import enums.Permission;

public abstract class User {
    private String userId;
    private String name;
    private String email;
    private String phone;
    private String username;
    private String password;
    private Role role;

    public User(String userId, String name, String email, String phone, String username, String password, Role role) {
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.phone = phone;
        this.name = name;
        this.password = password;
        this.role = role;
    }

    public String getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public Role getRole() {
        return role;
    }

    public boolean checkPassword(String password) {
        return this.password.equals(password);
    }

    public void updatePersonalInfo(String name, String email,
                                   String phone, String username, String password) {

        this.name = name;
        this.email = email;
        this.phone = phone;
        this.username = username;
        this.password = password;

    }

    public List<Permission> getPermissions() {

        List<Permission> permissions = new ArrayList<>();

        if (role == Role.ADMIN) {

            permissions.add(Permission.MANAGE_USERS);
            permissions.add(Permission.MANAGE_COURSES);
            permissions.add(Permission.MANAGE_SECTIONS);
            permissions.add(Permission.GENERATE_REPORTS);

        } else if (role == Role.STUDENT) {

            permissions.add(Permission.REGISTER_FOR_SECTION);
            permissions.add(Permission.WITHDRAW_FROM_SECTION);
            permissions.add(Permission.VIEW_SCHEDULE);

        } else if (role == Role.TEACHING_ASSISTANT) {

            permissions.add(Permission.VIEW_ASSIGNED_SECTIONS);
            permissions.add(Permission.VIEW_STUDENTS);
            permissions.add(Permission.VIEW_ENROLLMENT);

        } else if (role == Role.DOCTOR) {

            permissions.add(Permission.VIEW_ASSIGNED_COURSES);

        } else if (role == Role.LECTURER) {

            permissions.add(Permission.VIEW_ASSIGNED_SECTIONS);
            permissions.add(Permission.VIEW_SCHEDULE);

        }
        return permissions;
    }
}
