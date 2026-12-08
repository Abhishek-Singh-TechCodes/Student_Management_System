CREATE DATABASE IF NOT EXISTS student_management_db;
USE student_management_db;

CREATE TABLE IF NOT EXISTS students (
    id INT AUTO_INCREMENT PRIMARY KEY,
    roll_no VARCHAR(30) NOT NULL UNIQUE,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    phone VARCHAR(20) NOT NULL,
    course VARCHAR(60) NOT NULL,
    semester INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS attendance (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    attendance_date DATE NOT NULL,
    subject VARCHAR(80) NOT NULL,
    status ENUM('Present', 'Absent') NOT NULL,
    CONSTRAINT fk_att_student FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    CONSTRAINT uq_att_day UNIQUE (student_id, attendance_date, subject)
);

CREATE TABLE IF NOT EXISTS marks (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    subject VARCHAR(80) NOT NULL,
    marks_obtained DECIMAL(5, 2) NOT NULL,
    max_marks DECIMAL(5, 2) NOT NULL DEFAULT 100.00,
    exam_type VARCHAR(40) NOT NULL DEFAULT 'Semester',
    CONSTRAINT fk_marks_student FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    CONSTRAINT uq_marks_entry UNIQUE (student_id, subject, exam_type)
);

INSERT INTO students (roll_no, full_name, email, phone, course, semester)
SELECT * FROM (
    SELECT 'MCA2025-01' AS roll_no, 'Aarav Sharma' AS full_name, 'aarav.sharma@example.com' AS email, '9876543210' AS phone, 'MCA' AS course, 2 AS semester
    UNION ALL SELECT 'MCA2025-02', 'Priya Verma', 'priya.verma@example.com', '9876501234', 'MCA', 2
    UNION ALL SELECT 'MCA2025-03', 'Rohan Patel', 'rohan.patel@example.com', '9826011223', 'MCA', 2
) AS seed
WHERE NOT EXISTS (SELECT 1 FROM students LIMIT 1);
