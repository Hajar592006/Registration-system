package gui;

import manager.RegistrationManager;
import model.Section;
import model.Student;

import java.time.DayOfWeek;
import java.time.format.TextStyle;
import java.util.Locale;

/** Small helpers shared by several frames. */
final class UiUtil {

    private UiUtil() {
    }

    /** Human readable reason for a failed registration. */
    static String explainRegistrationFailure(RegistrationManager manager,
                                             Student student, Section section) {
        if (manager.isStudentRegistered(student, section)) {
            return "This student is already registered in section "
                    + section.getSectionId() + ".";
        }
        if (manager.isSectionFull(section)) {
            return "Section " + section.getSectionId() + " is full.";
        }
        return "There is a schedule conflict with another registered section.";
    }

    static String courseText(Section s) {
        if (s == null || s.getCourse() == null) {
            return "-";
        }
        return s.getCourse().getCode() + " - " + s.getCourse().getTitle();
    }

    static String lecturerText(Section s) {
        return s == null || s.getLecturer() == null ? "-" : s.getLecturer().getName();
    }

    static String timeText(Section s) {
        if (s == null || s.getStartTime() == null || s.getEndTime() == null) {
            return "-";
        }
        return s.getStartTime() + " - " + s.getEndTime();
    }

    static String dayText(DayOfWeek day) {
        return day == null ? "-" : day.getDisplayName(TextStyle.FULL, Locale.ENGLISH);
    }
}
