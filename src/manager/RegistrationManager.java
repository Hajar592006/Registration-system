package manager;

import service.DataFiles;

import enums.RegistrationStatus;
import model.Registration;
import model.Section;
import model.Student;
import service.FileManager;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class RegistrationManager {

    private final FileManager fileManager = new FileManager();

    private static final String FILE_NAME =
            DataFiles.REGISTRATIONS;

    private final ArrayList<Registration> registrations;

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

        String registrationId = generateRegistrationId();

        String semester = "Fall 2026";
        LocalDate registrationDate = LocalDate.now();
        RegistrationStatus status = RegistrationStatus.REGISTERED;

        Registration registration = new Registration(
                registrationId,
                student,
                section,
                semester,
                registrationDate,
                status
        );

        registrations.add(registration);
        saveToFile();

        return true;
    }

    private String generateRegistrationId() {

        int number = 1;
        boolean idExists;

        do {
            String candidateId = "R" + number;
            idExists = false;

            for (Registration registration : registrations) {

                if (registration != null
                        && Objects.equals(
                        registration.getRegistrationId(), candidateId)) {

                    idExists = true;
                    number++;
                    break;
                }
            }

        } while (idExists);

        return "R" + number;
    }

    private boolean hasScheduleConflict(
            Student student, Section newSection) {

        for (Registration registration : registrations) {

            if (registration == null
                    || registration.getStatus()
                    != RegistrationStatus.REGISTERED) {
                continue;
            }

            Student registeredStudent = registration.getStudent();
            Section existingSection = registration.getSection();

            if (registeredStudent == null || existingSection == null) {
                continue;
            }

            if (Objects.equals(
                    registeredStudent.getUserId(),
                    student.getUserId())
                    && hasTimeConflict(existingSection, newSection)) {

                return true;
            }
        }

        return false;
    }

    private boolean hasTimeConflict(Section s1, Section s2) {

        if (s1 == null || s2 == null) {
            return false;
        }

        if (s1.getDay() == null || s2.getDay() == null
                || s1.getStartTime() == null
                || s2.getStartTime() == null
                || s1.getEndTime() == null
                || s2.getEndTime() == null) {

            return false;
        }

        if (s1.getDay() != s2.getDay()) {
            return false;
        }

        return s1.getStartTime().isBefore(s2.getEndTime())
                && s2.getStartTime().isBefore(s1.getEndTime());
    }

    public boolean canWithdraw() {
        String deadline = System.getProperty("withdrawal.deadline", "");
        return deadline.isBlank() || !LocalDate.now().isAfter(LocalDate.parse(deadline));
    }

    public boolean dropSection(Student student, Section section) {

        if (!canWithdraw()) {
            return false;
        }

        if (student == null || section == null) {
            return false;
        }

        for (Registration registration : registrations) {

            if (registration == null
                    || registration.getStudent() == null
                    || registration.getSection() == null) {
                continue;
            }

            if (Objects.equals(
                    registration.getStudent().getUserId(),
                    student.getUserId())

                    && Objects.equals(
                    registration.getSection().getSectionId(),
                    section.getSectionId())

                    && registration.getStatus()
                    == RegistrationStatus.REGISTERED) {

                registration.updateStatus(RegistrationStatus.WITHDRAWN);

                saveToFile();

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

            if (registration == null
                    || registration.getStudent() == null
                    || registration.getSection() == null) {
                continue;
            }

            if (Objects.equals(
                    registration.getStudent().getUserId(),
                    student.getUserId())

                    && Objects.equals(
                    registration.getSection().getSectionId(),
                    section.getSectionId())

                    && registration.getStatus()
                    == RegistrationStatus.REGISTERED) {

                return true;
            }
        }

        return false;
    }

    public boolean isSectionFull(Section section) {

        if (section == null) {
            return true;
        }

        return getRegisteredStudentCount(section) >= section.getCapacity();
    }

    public ArrayList<Student> getStudentsInSection(Section section) {

        ArrayList<Student> students = new ArrayList<>();

        if (section == null) {
            return students;
        }

        for (Registration registration : registrations) {

            if (registration == null
                    || registration.getSection() == null
                    || registration.getStudent() == null) {
                continue;
            }

            if (Objects.equals(
                    registration.getSection().getSectionId(),
                    section.getSectionId())

                    && registration.getStatus()
                    == RegistrationStatus.REGISTERED) {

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

            if (registration == null
                    || registration.getStudent() == null
                    || registration.getSection() == null) {
                continue;
            }

            if (Objects.equals(
                    registration.getStudent().getUserId(),
                    student.getUserId())

                    && registration.getStatus()
                    == RegistrationStatus.REGISTERED) {

                sections.add(registration.getSection());
            }
        }

        return sections;
    }

    public int getAvailableSeats(Section section) {

        if (section == null) {
            return 0;
        }

        int availableSeats =
                section.getCapacity() - getRegisteredStudentCount(section);

        return Math.max(0, availableSeats);
    }

    public int getRegisteredStudentCount(Section section) {

        if (section == null) {
            return 0;
        }

        int count = 0;

        for (Registration registration : registrations) {

            if (registration == null
                    || registration.getSection() == null) {
                continue;
            }

            if (registration.getStatus()
                    == RegistrationStatus.REGISTERED

                    && Objects.equals(
                    registration.getSection().getSectionId(),
                    section.getSectionId())) {

                count++;
            }
        }

        return count;
    }

    public ArrayList<Registration> getAllRegistrations() {
        return registrations;
    }

    public boolean deleteRegistration(String registrationId) {

        if (registrationId == null) {
            return false;
        }

        for (int i = 0; i < registrations.size(); i++) {

            Registration registration = registrations.get(i);

            if (registration != null
                    && Objects.equals(
                    registration.getRegistrationId(), registrationId)) {

                registrations.remove(i);

                saveToFile();

                return true;
            }
        }

        return false;
    }



    public void saveToFile() {

        List<String> lines = new ArrayList<>();

        for (Registration registration : registrations) {

            if (registration == null) {
                continue;
            }

            String studentId = "";
            String sectionId = "";

            if (registration.getStudent() != null) {
                studentId = registration.getStudent().getUserId();
            }

            if (registration.getSection() != null) {
                sectionId = registration.getSection().getSectionId();
            }

            String line =
                    registration.getRegistrationId() + "|"
                            + studentId + "|"
                            + sectionId + "|"
                            + registration.getSemester() + "|"
                            + registration.getRegistrationDate() + "|"
                            + registration.getStatus();

            lines.add(line);
        }

        fileManager.writeToFile(FILE_NAME, lines);
    }



    public void loadFromFile(
            StudentManager studentManager,
            SectionManager sectionManager) {

        registrations.clear();

        if (studentManager == null || sectionManager == null) {
            return;
        }

        List<String> lines = fileManager.readFromFile(FILE_NAME);

        for (String line : lines) {

            String[] parts = line.split("\\|", -1);

            if (parts.length != 6) {
                System.out.println(
                        "Invalid Registration record: " + line);
                continue;
            }

            try {

                String registrationId = parts[0];
                String studentId = parts[1];
                String sectionId = parts[2];
                String semester = parts[3];

                LocalDate registrationDate =
                        LocalDate.parse(parts[4]);

                RegistrationStatus status =
                        RegistrationStatus.valueOf(parts[5]);

                Student student =
                        studentManager.findStudentById(studentId);

                Section section =
                        sectionManager.findSectionById(sectionId);

                if (student == null || section == null) {

                    System.out.println(
                            "Student or Section not found: "
                                    + registrationId);

                    continue;
                }

                boolean exists = false;

                for (Registration current : registrations) {

                    if (current != null
                            && Objects.equals(
                            current.getRegistrationId(),
                            registrationId)) {

                        exists = true;
                        break;
                    }
                }

                if (exists) {

                    System.out.println(
                            "Duplicate Registration skipped: "
                                    + registrationId);

                    continue;
                }

                Registration registration = new Registration(
                        registrationId,
                        student,
                        section,
                        semester,
                        registrationDate,
                        status
                );

                registrations.add(registration);

            } catch (RuntimeException e) {

                System.out.println(
                        "Invalid Registration record: " + line);
            }
        }
    }
}