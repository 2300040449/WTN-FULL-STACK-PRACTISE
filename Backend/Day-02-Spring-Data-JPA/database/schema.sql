CREATE DATABASE IF NOT EXISTS studentdb;
USE studentdb;

CREATE TABLE IF NOT EXISTS students (
    student_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_name VARCHAR(100) NOT NULL,
    department VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    marks DOUBLE NOT NULL CHECK (marks >= 0 AND marks <= 100)
);

INSERT INTO students (student_name, department, email, marks) VALUES
('Aarav Sharma', 'CSE', 'aarav.sharma@example.com', 88.5),
('Priya Nair', 'ECE', 'priya.nair@example.com', 92.0),
('Rohan Verma', 'CSE', 'rohan.verma@example.com', 76.0);

SELECT * FROM students;
SELECT * FROM students WHERE department = 'CSE';
SELECT * FROM students WHERE student_name = 'Priya Nair';
SELECT * FROM students WHERE marks > 80;
