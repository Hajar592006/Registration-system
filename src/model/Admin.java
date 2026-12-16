package model;

import enums.Role;
import enums.Permission;
import java.util.List;


public class Admin extends User {
    public Admin(String userId, String name, String email, String phone, String username, String password) {
        super(userId, name, email, phone, username, password, Role.ADMIN);
    }

    @Override
    public List<Permission> getPermissions() {
        return List.of(Permission.MANAGE_USERS, Permission.MANAGE_COURSES,
                Permission.MANAGE_SECTIONS, Permission.GENERATE_REPORTS);
    }
}
