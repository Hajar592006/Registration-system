
package model;

public class Section {

    // Attributes
    private String sectionId;
    private Course course;
    private Lecturer lecturer;
    private int capacity;

    // Constructor
    public Section(String sectionId, Course course, Lecturer lecturer, int capacity) {
        this.sectionId = sectionId;
        this.course = course;
        this.lecturer = lecturer;
        this.capacity = capacity;
    }

    // Getters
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

    // Setters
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

}
