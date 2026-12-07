package model;

import enums.Role;


public class Admin extends User {
    public Admin(String userId, String name, String email, String phone, String username, String password) {
        super(userId, name, email, phone, username, password, Role.ADMIN);
    }

    public void manageUsers() {
    }

    public void manageCourses() {
    }

    public void manageSections() {
    }

    public void generateReports() {
    }


}






