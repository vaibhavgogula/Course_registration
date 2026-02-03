CREATE DATABASE IF NOT EXISTS course_registration;
USE course_registration;

CREATE TABLE IF NOT EXISTS students (
    student_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS courses (
    course_id INT AUTO_INCREMENT PRIMARY KEY,
    course_name VARCHAR(100) NOT NULL,
    duration VARCHAR(50),
    fee INT
);

CREATE TABLE IF NOT EXISTS enrollments (
    enroll_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT,
    course_id INT,
    enrollment_date DATE DEFAULT (CURRENT_DATE),
    FOREIGN KEY (student_id) REFERENCES students(student_id),
    FOREIGN KEY (course_id) REFERENCES courses(course_id)
);

-- Insert a sample admin user (logic to be handled in app, or checking specifically for admin role. 
-- The user specs separated Student and Admin, but didn't specify an 'admins' table or role column.
-- I'll assume for now admins might be special students or just handled via a separate simple login flow hardcoded or a role column is better.
-- Given the specs: "students" table only shown. I will add a role column to students or just handle admin separately?
-- The specs say: "students" table. Admin features listed separately. 
-- Often in simple projects, there's a hardcoded admin or a role. I'll stick to the requested schema strictly for now, 
-- but maybe I'll add a separate 'admins' table or just handle it in code for simplicity since it wasn't requested.
-- Actually, the user asked for "Admin" features. I should probably create an Admin table or just hardcode checking.
-- I will strictly follow the provided schema for now. Maybe the Admin is just a user with specific credentials or I'll add an admins table just in case.
-- Re-reading: "DB Design (Simple)" -> only lists students, courses, enrollments.
-- I will assume the Admin might be handled via code or a hidden logic. Or I'll just stick to a boolean check in the Login?
-- Let's just create the tables requested.
