package manager;

import model.Section;
import model.Student;
import model.Lecturer;

import java.util.List;
import java.util.Objects;

public class ScheduleManager {

    private SectionManager sectionManager;
    private RegistrationManager registrationManager;

    public ScheduleManager(SectionManager sectionManager, RegistrationManager registrationManager) {

        if (sectionManager == null || registrationManager == null) {
            throw new IllegalArgumentException("Managers cannot be null.");
        }

        this.sectionManager = sectionManager;
        this.registrationManager = registrationManager;
    }

    public void printStudentSchedule(Student student) {

        if (student == null) {
            System.out.println("Invalid student.");
            return;
        }

        List<Section> sections = registrationManager.getStudentSections(student);

        System.out.println("Schedule for: " + student.getName());

        if (sections.isEmpty()) {
            System.out.println("No sections registered.");
            return;
        }

        for (Section section : sections) {

            if (section == null) {
                continue;
            }

            String courseTitle = section.getCourse() != null ? section.getCourse().getTitle() : "Unknown Course";

            System.out.println("Section: " + section.getSectionId() + " | Course: " + courseTitle + " | Day: " + section.getDay() + " | Start: " + section.getStartTime() + " | End: " + section.getEndTime());
        }
    }


    public void printLecturerSchedule(String lecturerId) {

        if (lecturerId == null || lecturerId.isBlank()) {
            System.out.println("Invalid lecturer ID.");
            return;
        }

        boolean found = false;

        System.out.println("Schedule for Lecturer: " + lecturerId);

        for (Section section : sectionManager.getAllSections()) {

            if (section == null) {
                continue;
            }

            Lecturer lecturer = section.getLecturer();

            if (lecturer != null && Objects.equals(lecturer.getUserId(), lecturerId)) {

                String courseTitle = section.getCourse() != null ? section.getCourse().getTitle() : "Unknown Course";

                System.out.println("Section: " + section.getSectionId() + " | Course: " + courseTitle + " | Day: " + section.getDay() + " | Start: " + section.getStartTime() + " | End: " + section.getEndTime());

                found = true;
            }
        }

        if (!found) {
            System.out.println("No sections assigned.");
        }
    }

    public boolean hasConflict(Section s1, Section s2) {

        if (s1 == null || s2 == null || s1 == s2) {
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

    public boolean findScheduleConflictForStudent(Student student) {

        if (student == null) {
            return false;
        }

        List<Section> sections = registrationManager.getStudentSections(student);

        for (int i = 0; i < sections.size(); i++) {

            for (int j = i + 1; j < sections.size(); j++) {

                Section s1 = sections.get(i);
                Section s2 = sections.get(j);

                if (hasConflict(s1, s2)) {

                    System.out.println("Schedule conflict for student: " + student.getName() + " between Section " + s1.getSectionId() + " and Section " + s2.getSectionId());

                    return true;
                }
            }
        }

        System.out.println("No schedule conflict found.");
        return false;
    }
}
