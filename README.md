# Student Management System in Java

A desktop Student Management System built with Java Swing and MySQL. It manages student records containing student ID, first name, last name, major, phone number, GPA and date of birth.

## Features

- Add a student record
- Display all student records
- Search by student ID, last name or major
- Sort records by first name, last name or major
- Modify a student's details
- Delete a student record
- Store records in a MySQL database

## Requirements

- JDK 8 or newer
- MySQL Server 8.x (or a compatible MySQL server)
- Maven 3.6 or newer

## Database setup

1. Start the MySQL server.
2. Import the included database script. From the project root, run:

   ```bash
   mysql -u root -p < database/student_data.sql
   ```

   The script creates the `studata` database, creates the `sdata` table and inserts the sample records.
3. Configure the database connection. The defaults are:
   - URL: `jdbc:mysql://localhost:3306/studata?useSSL=false&serverTimezone=UTC`
   - Username: `root`
   - Password: empty

   If your MySQL credentials differ, set these environment variables before running:
   - `DB_URL` (optional; overrides the default URL)
   - `DB_USER`
   - `DB_PASSWORD`

   Do not commit real database passwords to GitHub.

## Build and run

From the project root:

```bash
mvn clean compile
mvn exec:java
```

You can also open the folder containing `pom.xml` in IntelliJ IDEA and run `Main.java`. Maven will download the MySQL Connector/J dependency.

## Project structure

```text
src/main/java/
  AppGUI.java       Swing user interface and student operations
  Main.java         Application entry point
  Table.java        Converts query results into a Swing table model
  dbConnect.java    MySQL connection helper

database/
  student_data.sql  Database schema and sample data
```

## Notes

- Student IDs are unique in the supplied database schema.
- The application uses prepared statements for user-entered database values.
- The original sample records and database column names are retained.
