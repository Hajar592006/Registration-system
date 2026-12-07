package model;

import enums.Role;
import enums.RegistrationStatus;

public class Student extends User {
    private String major;

    public Student(String userId, String name, String email, String phone, String username, String password, Role role, String major) {
        super(userId, name, email, phone, username, password, role);
        this.major = major;

    }

    public String getMajor() {
        return major;
    }

    public void setMajor(String major) {

        this.major = major;
    }

    public void registerForSection(Section section) {
        Registration registration = new Registration("000", this, section, "2026");
        System.out.println("Registration created successfully");

    }

    public void withdrawFromSection(Registration registration) {
        registration.updateStatus(RegistrationStatus.WITHDRAWN);
        System.out.println("Withdrawal successful");

    }

    public void viewWeeklySchedule() {
        //
    }

}