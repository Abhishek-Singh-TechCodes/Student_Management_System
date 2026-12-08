# Student Management System (Java, JDBC, MySQL)

Simple Java Swing desktop application using JDBC and MySQL to manage student profiles, attendance, and academic marks.

## Project Files
- `database/schema.sql` - MySQL tables (`students`, `attendance`, `marks`) and sample data
- `src/sms/DBConnection.java` - Reads `db.properties` and opens a JDBC connection
- `src/sms/Student.java` - Student model class
- `src/sms/StudentDAO.java` - JDBC CRUD queries for students, attendance, and marks
- `src/sms/Main.java` - Swing tabbed UI and application entry point

## Setup & Run
1. Load the schema into MySQL:
   ```bash
   /usr/local/mysql/bin/mysql -u root -p < database/schema.sql
   ```
2. Copy `db.properties.example` to `db.properties` and add your MySQL password.
3. In Eclipse, right-click `src/sms/Main.java` -> **Run As -> Java Application**.
