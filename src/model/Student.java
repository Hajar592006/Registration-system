
package model;

import enums.Permission;
import java.util.List;
import enums.Role;
import manager.RegistrationManager;

public class Student extends User {

    private String major;

    public Student(String userId, String name, String email,
                   String phone, String username, String password,
                   Role role, String major) {

        super(userId, name, email, phone, username, password, role);
        this.major = major;
    }

    public String getMajor() {
        return major;
    }

    public void setMajor(String major) {
        this.major = major;
    }


    public boolean registerForSection(
            Section section,
            RegistrationManager registrationManager) {

        if (section == null || registrationManager == null) {
            return false;
        }

        return registrationManager.registerStudent(this, section);
    }

    public boolean withdrawFromSection(Section section, RegistrationManager registrationManager) {
        return registrationManager.dropSection(this, section);
    }

    @Override
    public List<Permission> getPermissions() {
        return List.of(Permission.REGISTER_FOR_SECTION, Permission.WITHDRAW_FROM_SECTION,
                Permission.VIEW_SCHEDULE);
    }
}
