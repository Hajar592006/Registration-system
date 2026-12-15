# University Course Registration System — Updated UML

> This diagram is based on the Java source files in the submitted final project ZIP (`src/`). It intentionally reflects the implemented code, not the earlier proposed design.

## 1. Model layer

```mermaid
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
        +User(...)
        +getUserId() String
        +getName() String
        +getEmail() String
        +getPhone() String
        +getUsername() String
        +getPassword() String
        +getRole() Role
        +checkPassword(password) boolean
        +updatePersonalInfo(...) void
        +getPermissions() List~Permission~
    }

    class Student {
        -String major
        +Student(...)
        +getMajor() String
        +setMajor(major) void
        +registerForSection(section, registrationManager) boolean
        +withdrawFromSection(registration) void
        +viewWeeklySchedule() void
    }

    class Admin {
        +Admin(...)
        +manageUsers() void
        +manageCourses() void
        +manageSections() void
        +generateReports() void
    }

    class Lecturer {
        -String department
        -String title
        +Lecturer(...)
        +getDepartment() String
        +setDepartment(department) void
        +getTitle() String
        +setTitle(title) void
        +viewAssignedSections() void
        +viewStudentsInSection() void
        +viewEnrollmentCount() void
        +viewSchedule() void
    }

    class Course {
        -String code
        -String title
        -int creditHours
        +Course(...)
        +getCode() String
        +setCode(code) void
        +getTitle() String
        +setTitle(title) void
        +getCreditHours() int
        +setCreditHours(creditHours) void
        +toFileRecord() String
    }

    class Section {
        -String sectionId
        -Course course
        -Lecturer lecturer
        -int capacity
        -DayOfWeek day
        -LocalTime startTime
        -LocalTime endTime
        +Section(...)
        +getSectionId() String
        +getCourse() Course
        +getLecturer() Lecturer
        +getCapacity() int
        +getDay() DayOfWeek
        +getStartTime() LocalTime
        +getEndTime() LocalTime
        +set...() void
    }

    class Registration {
        -String registrationId
        -Student student
        -Section section
        -String semester
        -LocalDate registrationDate
        -RegistrationStatus status
        +Registration(...)
        +updateStatus(newStatus) void
        +getRegistrationId() String
        +getStudent() Student
        +getSection() Section
        +getSemester() String
        +getRegistrationDate() LocalDate
        +getStatus() RegistrationStatus
    }

    class Role {
        <<enumeration>>
        ADMIN
        STUDENT
        LECTURER
        TEACHING_ASSISTANT
        DOCTOR
    }

    class Permission {
        <<enumeration>>
        MANAGE_USERS
        MANAGE_COURSES
        MANAGE_SECTIONS
        GENERATE_REPORTS
        REGISTER_FOR_SECTION
        WITHDRAW_FROM_SECTION
        VIEW_SCHEDULE
        VIEW_ASSIGNED_SECTIONS
        VIEW_STUDENTS
        VIEW_ENROLLMENT
        VIEW_ASSIGNED_COURSES
    }

    class RegistrationStatus {
        <<enumeration>>
        REGISTERED
        WITHDRAWN
    }

    User <|-- Student
    User <|-- Admin
    User <|-- Lecturer
    User --> Role : role
    User ..> Permission : returns permissions
    Course "1" <-- "0..*" Section : course
    Lecturer "1" <-- "0..*" Section : assigned lecturer
    Student "1" <-- "0..*" Registration : student
    Section "1" <-- "0..*" Registration : section
    Registration --> RegistrationStatus : status
    Student ..> RegistrationManager : delegates registration
```

### Important implementation differences from the old UML
- `Lecturer` is a concrete class. There are no `Doctor` or `TeachingAssistant` Java subclasses in the final source. `Role` contains `DOCTOR` and `TEACHING_ASSISTANT` values and `User.getPermissions()` branches on the role.
- `User` is abstract, but it does not declare abstract methods.
- `Section` does not implement `isFull()`, `getAvailableSeats()`, or `conflictsWith()`. Capacity and registration calculations are handled by `RegistrationManager`; schedule conflict checking is handled by `ScheduleManager`.
- `Registration` stores a `Student`, a `Section`, a semester, a date, and a `RegistrationStatus`.

## 2. Manager layer

```mermaid
classDiagram
    class AuthenticationManager {
        -List~User~ users
        -User currentUser
        +login(username, password) boolean
        +logout() void
        +checkRoleAndPermissions(role, permission) boolean
        +getCurrentUser() User
        +addUser(user) void
        +updateUser(id, updatedUser) boolean
        +removeUser(id) boolean
    }
    class AuthorizationManager {
        -AuthenticationManager authenticationManager
        +hasPermission(permission) boolean
        +hasRole(role) boolean
    }
    class StudentManager {
        -List~Student~ students
        +addStudent(student) boolean
        +findStudentById(id) Student
        +deleteStudent(id) boolean
        +updateStudent(id, student) boolean
        +getStudents() List~Student~
        +WriteToFile() void
        +ReadToFile() void
    }
    class CourseManager {
        -List~Course~ courses
        -String FILE_NAME
        +addCourse(course) boolean
        +updateCourse(code, title, creditHours) boolean
        +deleteCourse(code) boolean
        +findByCode(code) Course
        +searchByTitle(title) List~Course~
        +getAllCourses() List~Course~
        +saveToFile() void
        +loadFromFile() void
    }
    class SectionManager {
        -List~Section~ sections
        -FileManager fileManager
        -CourseManager courseManager
        -List~Lecturer~ lecturers
        +addSection(section) boolean
        +updateSection(id, section) boolean
        +deleteSection(id) boolean
        +findSectionById(id) Section
        +getAllSections() List~Section~
        +saveToFile() void
        +loadFromFile(courseManager, lecturers) void
    }
    class RegistrationManager {
        -FileManager fileManager
        -ArrayList~Registration~ registrations
        +registerStudent(student, section) boolean
        +dropSection(student, section) boolean
        +isStudentRegistered(student, section) boolean
        +isSectionFull(section) boolean
        +getStudentsInSection(section) ArrayList~Student~
        +getStudentSections(student) ArrayList~Section~
        +getAvailableSeats(section) int
        +getRegisteredStudentCount(section) int
        +getAllRegistrations() ArrayList~Registration~
        +deleteRegistration(id) boolean
        +saveToFile() void
        +loadFromFile(studentManager, sectionManager) void
    }
    class ScheduleManager {
        -SectionManager sectionManager
        -RegistrationManager registrationManager
        +printStudentSchedule(student) void
        +printLecturerSchedule(lecturerId) void
        +hasConflict(s1, s2) boolean
        +findScheduleConflictForStudent(student) boolean
    }

    AuthorizationManager --> AuthenticationManager
    AuthenticationManager o--> User
    StudentManager o--> Student
    CourseManager o--> Course
    SectionManager o--> Section
    SectionManager --> CourseManager
    SectionManager --> Lecturer
    SectionManager --> FileManager
    RegistrationManager o--> Registration
    RegistrationManager --> FileManager
    RegistrationManager ..> StudentManager : loads students
    RegistrationManager ..> SectionManager : loads sections
    ScheduleManager --> SectionManager
    ScheduleManager --> RegistrationManager
```

## 3. Service and persistence layer

```mermaid
classDiagram
    class AdminService {
        -StudentManager studentManager
        -CourseManager courseManager
        -AuthorizationManager authorizationManager
        -isAdmin() boolean
        +updateStudent(id, student) boolean
        +deleteStudent(id) boolean
        +addCourse(course) boolean
        +updateCourse(code, title, hours) boolean
        +deleteCourse(code) boolean
        +addStudent(student) boolean
    }
    class ReportManager {
        -StudentManager studentManager
        -CourseManager courseManager
        -SectionManager sectionManager
        -RegistrationManager registrationManager
        +printRegisteredStudentsReport() void
        +printCourseEnrollmentReport() void
        +printSectionReport() void
    }
    class FileManager {
        +readFromFile(fileName) List~String~
        +writeToFile(fileName, lines) void
    }
    class UserFileManager {
        -FileManager fileManager
        -String ADMIN_FILE
        -String LECTURER_FILE
        +saveAdmins(admins) void
        +loadAdmins() List~Admin~
        +saveLecturers(lecturers) void
        +loadLecturers() List~Lecturer~
    }
    class DataFiles {
        <<final utility>>
        +Path DATA_DIRECTORY
        +String STUDENTS
        +String ADMINS
        +String LECTURERS
        +String COURSES
        +String SECTIONS
        +String REGISTRATIONS
    }

    AdminService --> StudentManager
    AdminService --> CourseManager
    AdminService --> AuthorizationManager
    ReportManager --> StudentManager
    ReportManager --> CourseManager
    ReportManager --> SectionManager
    ReportManager --> RegistrationManager
    UserFileManager --> FileManager
    UserFileManager ..> Admin
    UserFileManager ..> Lecturer
```

## 4. GUI layer (main screens and helpers)

```mermaid
classDiagram
    class JFrame
    class JDialog
    class JPanel
    class JButton

    class LoginFrame
    class AdminFrame
    class UserManagementFrame
    class StudentFrame
    class LecturerFrame
    class CourseFrame
    class SectionFrame
    class RegistrationFrame
    class ReportsFrame
    class FormDialog
    class Dialogs
    class Theme
    class UiUtil

    JFrame <|-- LoginFrame
    JFrame <|-- AdminFrame
    JFrame <|-- UserManagementFrame
    JFrame <|-- StudentFrame
    JFrame <|-- LecturerFrame
    JFrame <|-- CourseFrame
    JFrame <|-- SectionFrame
    JFrame <|-- RegistrationFrame
    JFrame <|-- ReportsFrame
    JDialog <|-- FormDialog
    AdminFrame ..> UserManagementFrame
    AdminFrame ..> CourseFrame
    AdminFrame ..> SectionFrame
    AdminFrame ..> RegistrationFrame
    AdminFrame ..> ReportsFrame
    LoginFrame ..> AuthenticationManager
    LoginFrame ..> StudentManager
    LoginFrame ..> SectionManager
    LoginFrame ..> RegistrationManager
    LoginFrame ..> CourseManager
    AdminFrame ..> AuthenticationManager
    AdminFrame ..> UserFileManager
    StudentFrame ..> StudentManager
    StudentFrame ..> SectionManager
    StudentFrame ..> RegistrationManager
    LecturerFrame ..> SectionManager
    LecturerFrame ..> RegistrationManager
    RegistrationFrame ..> RegistrationManager
    RegistrationFrame ..> StudentManager
    RegistrationFrame ..> SectionManager
    ReportsFrame ..> CourseManager
    ReportsFrame ..> SectionManager
    ReportsFrame ..> RegistrationManager
    CourseFrame ..> CourseManager
    SectionFrame ..> SectionManager
    UserManagementFrame ..> StudentManager
    UserManagementFrame ..> UserFileManager
    FormDialog ..> Theme
    Dialogs ..> JOptionPane
    Theme ..> JPanel
    Theme ..> JButton
```

> GUI diagram is intentionally high-level: it shows the main windows and their service/manager dependencies, not every Swing widget, listener, or private helper method.

## 5. Application startup
`app.Main` loads students, admins, lecturers, courses, sections, and registrations; combines users into a `List<User>`; creates `AuthenticationManager`; then opens `LoginFrame` on the Swing event-dispatch thread.

## 6. Relationship guide
- **Inheritance:** `Student`, `Admin`, and `Lecturer` extend the abstract `User` class. GUI windows extend Swing `JFrame`; `FormDialog` extends `JDialog`.
- **Association:** `Section` refers to one `Course` and one `Lecturer`; `Registration` refers to one `Student` and one `Section`.
- **Dependency:** Managers and services call other classes to complete their responsibilities.
- **Multiplicity:** `1` means one; `0..*` means zero or many.
- **Important:** The UML represents the code inspected in the ZIP. If the source is changed, update the diagram again.
