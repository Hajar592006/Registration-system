
package model;

import java.time.DayOfWeek;
import java.time.LocalTime;

public class Section {

    private String sectionId;
    private Course course;
    private Lecturer lecturer;
    private int capacity;
    private DayOfWeek day;
    private LocalTime startTime;
    private LocalTime endTime;

    public Section(String sectionId, Course course, Lecturer lecturer,
                   int capacity, DayOfWeek day,
                   LocalTime startTime, LocalTime endTime) {

        this.sectionId = sectionId;
        this.course = course;
        this.lecturer = lecturer;
        this.capacity = capacity;
        this.day = day;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public String getSectionId() {
        return sectionId;
    }

    public Course getCourse() {
        return course;
    }

    public Lecturer getLecturer() {
        return lecturer;
    }

    public int getCapacity() {
        return capacity;
    }

    public DayOfWeek getDay() {
        return day;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setSectionId(String sectionId) {
        this.sectionId = sectionId;
    }

    public void setCourse(Course course) {
        this.course = course;
    }

    public void setLecturer(Lecturer lecturer) {
        this.lecturer = lecturer;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public void setDay(DayOfWeek day) {
        this.day = day;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }
}
