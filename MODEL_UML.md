# UML --- University Course Registration System

This UML is based on `MODEL_DESIGN_SIMPLE.md`. It shows the agreed
classes, fields, main methods, and relationships.

## 1. Model Classes

``` mermaid
classDiagram
    class User {
        <<abstract>>
        -String userId
        -String name
        -String email
        -String phone
        -String username
        -String password
        -Role role
        +updatePersonalInfo()
        +getPermissions()
    }

    class Student {
        -String major
        +registerForSection()
        +withdrawFromSection()
        +viewWeeklySchedule()
    }

    class Admin {
        +manageUsers()
        +manageCourses()
        +manageSections()
        +generateReports()
    }

    class Lecturer {
        <<abstract>>
        -String department
        -String title
        +viewAssignedSections()
        +viewStudentsInSection()
        +viewEnrollmentCount()
        +viewSchedule()
    }

    class TeachingAssistant {
    }

    class Doctor {
    }

    class Course {
        -String courseCode
        -String title
        -int creditHours
        +toFileRecord()
    }

    class Section {
        -String sectionId
        -Course course
        -Lecturer lecturer
        -int capacity
        -DayOfWeek day
        -LocalTime startTime
        -LocalTime endTime
        +isFull()
        +getAvailableSeats()
        +conflictsWith()
    }

    class Registration {
        -String registrationId
        -Student student
        -Section section
        -String semester
        -LocalDate registrationDate
        -RegistrationStatus status
        +updateStatus()
    }

    class Role {
        <<enumeration>>
        ADMIN
        STUDENT
        LECTURER
        TEACHING_ASSISTANT
        DOCTOR
    }

    class RegistrationStatus {
        <<enumeration>>
        REGISTERED
        WITHDRAWN
    }

    class Permission {
        <<enumeration>>
        Values to be agreed
    }

    User <|-- Student
    User <|-- Admin
    User <|-- Lecturer
    Lecturer <|-- TeachingAssistant
    Lecturer <|-- Doctor

    Course "1" --> "0..*" Section : has offerings
    Lecturer "1" --> "0..*" Section : teaches
    Student "1" --> "0..*" Registration : enrollments
    Section "1" --> "0..*" Registration : registrations

    User --> Role : has role
    User ..> Permission : permissions
    Registration --> RegistrationStatus : status
```

## 2. Manager Classes

``` mermaid
classDiagram
    class StudentManager {
        -List~Student~ students
        +addStudent(Student) boolean
        +updateStudent(id, Student) boolean
        +deleteStudent(id) boolean
        +getAllStudents() List~Student~
        +findStudentById(id) Student
    }

    class CourseManager {
        -List~Course~ courses
        +addCourse(Course) boolean
        +updateCourse(...) boolean
        +deleteCourse(code) boolean
        +findByCode(code) Course
        +searchByTitle(title) List~Course~
        +getAllCourses() List~Course~
    }

    class SectionManager {
        +addSection(Section) boolean
        +updateSection(...) boolean
        +deleteSection(id) boolean
        +findSectionById(id) Section
        +getAllSections() List~Section~
    }

    class RegistrationManager {
        -List~Registration~ registrations
        +registerStudent(Student, Section) boolean
        +dropSection(Student, Section) boolean
        +isStudentRegistered(Student, Section) boolean
        +isSectionFull(Section) boolean
        +getStudentsInSection(Section) List~Student~
        +getStudentSections(Student) List~Section~
        +getAllRegistrations() List~Registration~
    }

    class ScheduleManager {
        +printStudentSchedule(studentId)
        +printLecturerSchedule(lecturerId)
        +hasConflict(Section, Section) boolean
        +findScheduleConflicts(Student)
    }

    class AuthenticationManager {
        +login()
        +logout()
        +checkRoleAndPermissions()
    }

    class ReportManager {
        +generateRegistrationReport()
        +generateCourseReport()
        +getSectionEnrollment()
        +getAvailableSeats()
    }

    class FileManager {
        +readFile()
        +writeFile()
    }

    StudentManager ..> Student : manages
    CourseManager ..> Course : manages
    SectionManager ..> Section : manages
    SectionManager ..> Course : uses
    SectionManager ..> Lecturer : assigns
    RegistrationManager ..> Registration : manages
    RegistrationManager ..> Student : uses
    RegistrationManager ..> Section : registers into
    ScheduleManager ..> Student : schedules
    ScheduleManager ..> Lecturer : schedules
    ScheduleManager ..> Section : checks
    AuthenticationManager ..> User : authenticates
    AuthenticationManager ..> Role : checks
    AuthenticationManager ..> Permission : checks
    ReportManager ..> Registration : reports
    ReportManager ..> Section : reports
    FileManager ..> StudentManager : persistence support
    FileManager ..> CourseManager : persistence support
    FileManager ..> SectionManager : persistence support
    FileManager ..> RegistrationManager : persistence support
```

## 3. Relationship guide

-   **Inheritance (`<|--`)**: Student, Admin, and Lecturer are types of
    User and inherit its shared fields.
-   **Association (`-->`)**: classes know about/use each other. Example:
    a Section is connected to a Course and Lecturer.
-   **Dependency (`..>`)**: a Manager uses another class to perform its
    job.
-   **Multiplicity (`1`, `0..*`, `1..*`)**: number of related objects:
    -   `1` = exactly one.
    -   `0..*` = zero or many.
    -   `1..*` = one or many.

## 4. Decisions shown in this UML

This UML reflects the simplified design: 1. A Section has one
meeting time, represented by `day`, `startTime`, and `endTime`. 2.
Lecturer is an abstract type with two subtypes: `TeachingAssistant`
and `Doctor`. 3. Registration uses `RegistrationStatus` (`REGISTERED`
/ `WITHDRAWN`), not a Boolean. 4. Students registered in a Section are
found through Registration records; they are not duplicated as a
separate stored list inside Section. 5. Registration is for a Section,
not only a Course. 6. A Section has one assigned Lecturer (either a
TeachingAssistant or Doctor) in the current design.

If the team agrees to change one of these, update both this UML and
`MODEL_DESIGN_SIMPLE.md` before coding.
