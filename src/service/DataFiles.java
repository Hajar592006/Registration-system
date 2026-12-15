package service;

import java.nio.file.Path;

public final class DataFiles {

    private DataFiles() {
    }

    public static final Path DATA_DIRECTORY =
            Path.of("src", "data");

    public static final String STUDENTS =
            DATA_DIRECTORY.resolve("Students.txt").toString();

    public static final String ADMINS =
            DATA_DIRECTORY.resolve("Admins.txt").toString();

    public static final String LECTURERS =
            DATA_DIRECTORY.resolve("Lecturers.txt").toString();

    public static final String COURSES =
            DATA_DIRECTORY.resolve("Courses.txt").toString();

    public static final String SECTIONS =
            DATA_DIRECTORY.resolve("Sections.txt").toString();

    public static final String REGISTRATIONS =
            DATA_DIRECTORY.resolve("Registrations.txt").toString();
}
