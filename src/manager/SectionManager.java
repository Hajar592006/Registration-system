package manager;

import model.Section;
import model.Course;
import model.Lecturer;
import service.FileManager;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class SectionManager {

    private static final String FILE_NAME = "Sections.txt";

    private List<Section> sections;

    private FileManager fileManager;
    private CourseManager courseManager;
    private List<Lecturer> lecturers;

    // Default Constructor
    public SectionManager() {
        sections = new ArrayList<>();
        fileManager = new FileManager();
        lecturers = new ArrayList<>();
    }

    // Constructor for loading Sections
    public SectionManager(CourseManager courseManager, List<Lecturer> lecturers) {
        this();

        loadFromFile(courseManager, lecturers);
    }

    // Add Section
    public boolean addSection(Section section) {

        if (section == null ||
                section.getSectionId() == null ||
                section.getSectionId().isBlank() ||
                findSectionById(section.getSectionId()) != null) {

            return false;
        }

        sections.add(section);
        saveToFile();

        return true;
    }

    // Update Section
    public boolean updateSection(String id, Section updatedSection) {

        if (id == null ||
                updatedSection == null ||
                updatedSection.getSectionId() == null ||
                updatedSection.getSectionId().isBlank()) {

            return false;
        }

        for (int i = 0; i < sections.size(); i++) {

            if (sections.get(i).getSectionId().equals(id)) {

                Section existingSection =
                        findSectionById(updatedSection.getSectionId());

                if (existingSection != null &&
                        !Objects.equals(existingSection.getSectionId(), id)) {

                    return false;
                }

                sections.set(i, updatedSection);
                saveToFile();

                return true;
            }
        }

        return false;
    }

    // Delete Section
    public boolean deleteSection(String id) {

        Section section = findSectionById(id);

        if (section == null) {
            return false;
        }

        sections.remove(section);
        saveToFile();

        return true;
    }

    // Find Section By ID
    public Section findSectionById(String id) {

        if (id == null) {
            return null;
        }

        for (Section section : sections) {

            if (section.getSectionId().equals(id)) {
                return section;
            }
        }

        return null;
    }

    // Get All Sections
    public List<Section> getAllSections() {
        return new ArrayList<>(sections);
    }

    // Save Sections To File
    public void saveToFile() {

        List<String> lines = new ArrayList<>();

        for (Section section : sections) {

            String courseCode = "";
            String lecturerId = "";
            String day = "";
            String startTime = "";
            String endTime = "";

            if (section.getCourse() != null) {
                courseCode = section.getCourse().getCode();
            }

            if (section.getLecturer() != null) {
                lecturerId = section.getLecturer().getUserId();
            }

            if (section.getDay() != null) {
                day = section.getDay().name();
            }

            if (section.getStartTime() != null) {
                startTime = section.getStartTime().toString();
            }

            if (section.getEndTime() != null) {
                endTime = section.getEndTime().toString();
            }

            String line =
                    section.getSectionId() + "|" +
                            courseCode + "|" +
                            lecturerId + "|" +
                            section.getCapacity() + "|" +
                            day + "|" +
                            startTime + "|" +
                            endTime;

            lines.add(line);
        }

        fileManager.writeToFile(FILE_NAME, lines);
    }

    // Load Sections From File
    public void loadFromFile(
            CourseManager courseManager,
            List<Lecturer> lecturers) {

        this.courseManager = courseManager;
        this.lecturers = lecturers;

        sections.clear();

        List<String> lines = fileManager.readFromFile(FILE_NAME);

        for (String line : lines) {

            String[] parts = line.split("\\|", -1);

            if (parts.length != 7) {
                System.out.println("Invalid Section record: " + line);
                continue;
            }

            try {

                String sectionId = parts[0];
                String courseCode = parts[1];
                String lecturerId = parts[2];

                int capacity = Integer.parseInt(parts[3]);

                DayOfWeek day = DayOfWeek.valueOf(parts[4]);

                LocalTime startTime = LocalTime.parse(parts[5]);
                LocalTime endTime = LocalTime.parse(parts[6]);

                // Find the Course using its code
                Course course = courseManager.findByCode(courseCode);

                // Find the Lecturer using their ID
                Lecturer lecturer = null;

                for (Lecturer currentLecturer : lecturers) {

                    if (currentLecturer.getUserId().equals(lecturerId)) {
                        lecturer = currentLecturer;
                        break;
                    }
                }

                // Skip records with missing references
                if (course == null || lecturer == null) {
                    System.out.println(
                            "Course or Lecturer not found for Section: " + sectionId
                    );
                    continue;
                }

                // Prevent duplicate Sections
                if (findSectionById(sectionId) != null) {
                    System.out.println(
                            "Duplicate Section skipped: " + sectionId
                    );
                    continue;
                }

                Section section = new Section(
                        sectionId,
                        course,
                        lecturer,
                        capacity,
                        day,
                        startTime,
                        endTime
                );

                sections.add(section);

            } catch (RuntimeException e) {

                System.out.println("Invalid Section record: " + line);
            }
        }
    }
}
