package model;

import enums.RegistrationStatus;

import java.time.LocalDate;

public class Registration {

    private final String registrationId;
    private Student student;
    private Section section;
    private String semester;
    private LocalDate registrationDate;
    private RegistrationStatus status;

    public Registration(
            String registrationId,
            Student student,
            Section section,
            String semester,
            LocalDate registrationDate,
            RegistrationStatus status) {

        this.registrationId = registrationId;
        this.student = student;
        this.section = section;
        this.semester = semester;
        this.registrationDate = registrationDate;
        this.status = status;
    }

    public void updateStatus(RegistrationStatus newStatus) {
        this.status = newStatus;
    }

    public String getRegistrationId() {
        return registrationId;
    }

    public Section getSection() {
        return section;
    }

    public Student getStudent() {
        return student;
    }

    public String getSemester() {
        return semester;
    }

    public LocalDate getRegistrationDate() {
        return registrationDate;
    }

    public RegistrationStatus getStatus() {
        return status;
    }
}