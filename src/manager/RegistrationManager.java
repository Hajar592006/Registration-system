package manager;

import model.Registration;
import enums.RegistrationStatus;
import model.Section;
import model.Student;

import java.util.ArrayList;
import java.util.Objects;

public class RegistrationManager {

    private ArrayList<Registration> registrations;

    public RegistrationManager() {
        registrations = new ArrayList<>();
    }


    public boolean registerStudent(Student student, Section section) {

        if (student == null || section == null) {
            return false;
        }

        if (isStudentRegistered(student, section)) {
            return false;
        }

        if (isSectionFull(section)) {
            return false;
        }

        if (hasScheduleConflict(student, section)) {
            return false;
        }

        String registrationId = "R" + (registrations.size() + 1);

        Registration registration = new Registration(registrationId, student, section, "Fall 2026");

        registrations.add(registration);

        return true;
    }

    private boolean hasScheduleConflict(Student student, Section newSection) {

        for (Registration registration : registrations) {

            if (registration.getStatus() != RegistrationStatus.REGISTERED) {
                continue;
            }

            Student registeredStudent = registration.getStudent();
            Section existingSection = registration.getSection();

            if (registeredStudent == null || existingSection == null) {
                continue;
            }


            if (java.util.Objects.equals(registeredStudent.getUserId(), student.getUserId())) {

                if (hasTimeConflict(existingSection, newSection)) {
                    return true;
                }
            }
        }

        return false;
    }

    private boolean hasTimeConflict(Section s1, Section s2) {

        if (s1 == null || s2 == null) {
            return false;
        }

        if (s1.getDay() == null || s2.getDay() == null || s1.getStartTime() == null || s2.getStartTime() == null || s1.getEndTime() == null || s2.getEndTime() == null) {

            return false;
        }

        if (s1.getDay() != s2.getDay()) {
            return false;
        }

        return s1.getStartTime().isBefore(s2.getEndTime()) && s2.getStartTime().isBefore(s1.getEndTime());
    }


    public boolean dropSection(Student student, Section section) {

        if (student == null || section == null) {
            return false;
        }

        for (Registration registration : registrations) {

            if (Objects.equals(registration.getStudent().getUserId(), student.getUserId()) &&

                    Objects.equals(registration.getSection().getSectionId(), section.getSectionId()) &&

                    registration.getStatus() == RegistrationStatus.REGISTERED) {

                registration.updateStatus(RegistrationStatus.WITHDRAWN);

                return true;
            }
        }

        return false;
    }


    public boolean isStudentRegistered(Student student, Section section) {

        if (student == null || section == null) {
            return false;
        }

        for (Registration registration : registrations) {

            if (Objects.equals(registration.getStudent().getUserId(), student.getUserId()) &&

                    Objects.equals(registration.getSection().getSectionId(), section.getSectionId()) &&

                    registration.getStatus() == RegistrationStatus.REGISTERED) {

                return true;
            }
        }

        return false;
    }


    public boolean isSectionFull(Section section) {

        if (section == null) {
            return true;
        }

        int count = 0;

        for (Registration registration : registrations) {

            if (Objects.equals(registration.getSection().getSectionId(), section.getSectionId()) &&

                    registration.getStatus() == RegistrationStatus.REGISTERED) {

                count++;
            }
        }

        return count >= section.getCapacity();
    }


    public ArrayList<Student> getStudentsInSection(Section section) {

        ArrayList<Student> students = new ArrayList<>();

        if (section == null) {
            return students;
        }


        for (Registration registration : registrations) {

            if (Objects.equals(registration.getSection().getSectionId(), section.getSectionId()) &&

                    registration.getStatus() == RegistrationStatus.REGISTERED) {

                students.add(registration.getStudent());
            }
        }

        return students;
    }


    public ArrayList<Section> getStudentSections(Student student) {

        ArrayList<Section> sections = new ArrayList<>();


        if (student == null) {
            return sections;
        }

        for (Registration registration : registrations) {

            if (Objects.equals(registration.getStudent().getUserId(), student.getUserId()) &&

                    registration.getStatus() == RegistrationStatus.REGISTERED) {

                sections.add(registration.getSection());
            }
        }

        return sections;
    }

    public int getAvailableSeats(Section section) {

        if (section == null) {
            return 0;
        }

        int availableSeats = section.getCapacity() - getRegisteredStudentCount(section);

        return Math.max(0, availableSeats);
    }


    public int getRegisteredStudentCount(Section section) {

        if (section == null) {
            return 0;
        }

        int count = 0;

        for (Registration registration : registrations) {

            if (registration.getSection() != null && registration.getStatus() == RegistrationStatus.REGISTERED && Objects.equals(registration.getSection().getSectionId(), section.getSectionId())) {

                count++;
            }
        }

        return count;
    }


    public ArrayList<Registration> getAllRegistrations() {
        return registrations;
    }
}
