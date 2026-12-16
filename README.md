# University Course Registration System

Java Swing project. JDK 17 or 21 is required.

## Run

1. Extract the ZIP and open the `Registration-system` folder containing `src` in IntelliJ IDEA.
2. Select an installed JDK 17 or 21 in File > Project Structure > Project SDK if IntelliJ requests it.
3. Run `app.Main` from `src/app/Main.java` or use `Run-App.bat` on Windows. The working directory must be the project root.
4. Run `Run-Tests.bat` on Windows to compile and run the smoke tests in a temporary copy of the data.

## Data

All files are read from `src/data`. The working copy's existing students, admin, lecturers, courses, sections and registration history are retained from the locations used by the original application. The original text-file password storage is retained for this course project; do not use real passwords.

## Withdrawal policy

By default active registrations can be withdrawn. If the university specifies a deadline, set the VM option `-Dwithdrawal.deadline=YYYY-MM-DD` (replace with the actual date). No university deadline was supplied.

## Changes

Unified file paths, editable personal profiles with fixed IDs, role permissions, course/section reports, and prevention of conflicts when editing an occupied section. Existing file IO and GUI design were retained. The original Git history is included; no changes have been pushed.
