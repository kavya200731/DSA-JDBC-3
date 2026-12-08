# Task 20 – Training Institute Management System

## Database setup

Run `schema.sql` in MySQL to create `training_institute_db` and the `students`,
`courses`, and `enrollments` tables. Enrollment foreign keys use `ON DELETE
RESTRICT`, so a student with enrollment records cannot be deleted.

Set `DB_URL` to a JDBC URL for `training_institute_db`, for example
`jdbc:mysql://localhost:3306/training_institute_db`, and set `DB_USER` and
`DB_PASSWORD`. Include the MySQL Connector/J driver on the classpath.

Compile the Java files in this folder together and run `Main`.

## Application features

`StudentDAO`, `CourseDAO`, and `EnrollmentDAO` contain the SQL operations;
`TrainingInstituteService` handles validation and keeps `ArrayList<Student>` and
`HashMap<Integer, Course>` current; `DBConnection` opens database connections.
The console supports student and course creation, enrollment, student search and
updates, FK-constrained deletion, enrollment/course reports, pending fees, and
course collection totals. Enrollment creation uses a transaction and rolls back
if validation or an insert fails.
