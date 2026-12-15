
package service;

import manager.StudentManager;
import manager.CourseManager;
import manager.SectionManager;
import manager.RegistrationManager;

import model.Student;
import model.Course;
import model.Section;
import model.Registration;

import enums.RegistrationStatus;

import java.util.List;

public class ReportManager {

    private StudentManager studentManager;
    private CourseManager courseManager;
    private SectionManager sectionManager;
    private RegistrationManager registrationManager;

    public ReportManager(StudentManager studentManager,
                         CourseManager courseManager,
                         SectionManager sectionManager,
                         RegistrationManager registrationManager) {

        this.studentManager = studentManager;
        this.courseManager = courseManager;
        this.sectionManager = sectionManager;
        this.registrationManager = registrationManager;
    }


    public void printRegisteredStudentsReport() {

        System.out.println("REGISTERED STUDENTS REPORT");

        List<Registration> registrations =
                registrationManager.getAllRegistrations();

        int count = 0;

        for (Registration registration : registrations) {

            if (registration.getStatus() == RegistrationStatus.REGISTERED) {

                Student student = registration.getStudent();
                Section section = registration.getSection();

                if (student != null && section != null) {

                    System.out.println(
                            "Student: " + student.getName()
                                    + " | Course: " + section.getCourse().getTitle()
                                    + " | Section: " + section.getSectionId()
                    );

                    count++;
                }
            }
        }

        System.out.println("Total Active Registrations: " + count);
    }


    public void printCourseEnrollmentReport() {

        System.out.println("COURSE ENROLLMENT REPORT");

        for (Course course : courseManager.getAllCourses()) {

            int count = 0;

            for (Registration registration :
                    registrationManager.getAllRegistrations()) {

                if (registration.getStatus() == RegistrationStatus.REGISTERED &&
                        registration.getSection() != null &&
                        registration.getSection().getCourse() != null &&
                        registration.getSection().getCourse().getCode()
                                .equals(course.getCode())) {

                    count++;
                }
            }

            System.out.println(
                    "Course: " + course.getTitle()
                            + " | Code: " + course.getCode()
                            + " | Enrolled Students: " + count
            );
        }
    }


    public void printSectionReport() {

        System.out.println("SECTION REPORT");

        for (Section section : sectionManager.getAllSections()) {

            int registeredStudents =
                    registrationManager.getRegisteredStudentCount(section);

            int availableSeats =
                    registrationManager.getAvailableSeats(section);

            System.out.println(
                    "Section: " + section.getSectionId()
                            + " | Course: " + section.getCourse().getTitle()
                            + " | Registered Students: " + registeredStudents
                            + " | Available Seats: " + availableSeats
                            + " | Maximum Capacity: " + section.getCapacity()
            );
        }
    }
}
