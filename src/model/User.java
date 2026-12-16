package model;

import java.util.List;

import enums.Role;
import enums.Permission;

public abstract class User {
    private final String userId;
    private String name;
    private String email;
    private String phone;
    private String username;
    private String password;
    private final Role role;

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

    public abstract List<Permission> getPermissions();
}
