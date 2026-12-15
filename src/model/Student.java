
package model;

import enums.RegistrationStatus;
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

    // Register for a Section
    public boolean registerForSection(
            Section section,
            RegistrationManager registrationManager) {

        if (section == null || registrationManager == null) {
            return false;
        }

        return registrationManager.registerStudent(this, section);
    }

    // Withdraw from a Section
    public void withdrawFromSection(Registration registration) {

        if (registration == null) {
            return;
        }

        registration.updateStatus(RegistrationStatus.WITHDRAWN);

        System.out.println("Withdrawal successful");
    }

    // View Weekly Schedule
    public void viewWeeklySchedule() {
        //
    }
}
