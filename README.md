# Student Management System (Java + MySQL)

A college-level intermediate Java desktop project using Java 17, Swing, JDBC and MySQL.

## Features
- Add, view, search, update and delete student records.
- Record/update subject marks for an exam.
- Record/update daily attendance (present/absent).
- Generate a student report containing marks and attendance percentage.
- Uses prepared statements and foreign keys. Deleting a student also deletes related marks and attendance.

## Requirements
- JDK 17 or later
- MySQL Server 8.x (or compatible)
- Maven 3.8+
- IntelliJ IDEA / Eclipse / VS Code (optional)

## Setup
1. Start MySQL Server.
2. Open `database/student_management.sql` in MySQL Workbench and execute it.
3. Open `src/main/java/com/studentapp/DBConnection.java`.
4. Change `USER` and `PASSWORD` to your local MySQL username and password.
   - Example: `USER = "root";`
   - Example: `PASSWORD = "your_actual_password";`
5. Open a terminal in the project folder and run:

   ```bash
   mvn clean compile
   mvn exec:java -Dexec.mainClass="com.studentapp.Main"
   ```

   If the `exec:java` goal is not available, add this plugin to `pom.xml` under `<build><plugins>`:
   ```xml
   <plugin>
     <groupId>org.codehaus.mojo</groupId>
     <artifactId>exec-maven-plugin</artifactId>
     <version>3.5.0</version>
   </plugin>
   ```
   Then run the command again.

   Alternatively, run `com.studentapp.Main` from your IDE after Maven has downloaded dependencies.

## How to use
- **Students:** Add students. Select a row to edit or delete. Search by roll number, name or department.
- **Marks:** Enter the student's numeric database ID (shown in the first column of Students), exam, subject, marks and maximum marks. Re-saving the same exam/subject updates the existing entry.
- **Attendance:** Enter student ID, date in `YYYY-MM-DD` format and status. Re-saving the same date updates attendance.
- **Reports:** Enter a student ID to display their marks and attendance percentage.

## Database design
- `students`: student profile and contact details.
- `marks`: subject-wise marks for each exam.
- `attendance`: one attendance record per student per date.

## Concepts demonstrated
Encapsulation, DAO pattern, Swing event handling, JDBC, PreparedStatement, CRUD, relational database design, foreign keys, exception handling, input validation, SQL aggregation and date handling.

## Important notes
- This is an educational project, not a production student information system.
- The database password is kept in `DBConnection.java` for simplicity. Do not commit real credentials to a public repository; use environment variables for a deployed application.
- Marks and attendance tabs use the numeric Student ID from the Students table, not the roll number.
