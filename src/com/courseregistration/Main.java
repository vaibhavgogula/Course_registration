package com.courseregistration;

import com.courseregistration.dao.CourseDAO;
import com.courseregistration.dao.EnrollmentDAO;
import com.courseregistration.dao.StudentDAO;
import com.courseregistration.model.Course;
import com.courseregistration.model.Enrollment;
import com.courseregistration.model.Student;

import java.util.List;
import java.util.Scanner;

public class Main {
    private static Scanner scanner = new Scanner(System.in);
    private static StudentDAO studentDAO = new StudentDAO();
    private static CourseDAO courseDAO = new CourseDAO();
    private static EnrollmentDAO enrollmentDAO = new EnrollmentDAO();
    private static Student loggedInStudent = null;

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n--- Course Registration System ---");
            System.out.println("1. Student Register");
            System.out.println("2. Student Login");
            System.out.println("3. Admin Login");
            System.out.println("4. Exit");
            System.out.print("Enter choice: ");

            int choice = -1;
            if (scanner.hasNextInt()) {
                choice = scanner.nextInt();
                scanner.nextLine(); // consume newline
            } else {
                scanner.nextLine();
                System.out.println("Invalid input.");
                continue;
            }

            switch (choice) {
                case 1:
                    registerStudent();
                    break;
                case 2:
                    loginStudent();
                    break;
                case 3:
                    adminLogin();
                    break;
                case 4:
                    System.out.println("Exiting...");
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private static void registerStudent() {
        System.out.print("Enter Name: ");
        String name = scanner.nextLine();
        System.out.print("Enter Email: ");
        String email = scanner.nextLine();
        System.out.print("Enter Password: ");
        String password = scanner.nextLine();

        Student student = new Student(name, email, password);
        if (studentDAO.registerStudent(student)) {
            System.out.println("Registration successful!");
        } else {
            System.out.println("Registration failed. Email might already exist.");
        }
    }

    private static void loginStudent() {
        System.out.print("Enter Email: ");
        String email = scanner.nextLine();
        System.out.print("Enter Password: ");
        String password = scanner.nextLine();

        loggedInStudent = studentDAO.login(email, password);
        if (loggedInStudent != null) {
            System.out.println("Login successful! Welcome " + loggedInStudent.getName());
            studentMenu();
        } else {
            System.out.println("Invalid credentials.");
        }
    }

    private static void studentMenu() {
        while (true) {
            System.out.println("\n--- Student Menu ---");
            System.out.println("1. View Available Courses");
            System.out.println("2. Enroll in Course");
            System.out.println("3. View My Enrollments");
            System.out.println("4. Drop Course");
            System.out.println("5. Logout");
            System.out.print("Enter choice: ");

            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    viewCourses();
                    break;
                case 2:
                    enrollInCourse();
                    break;
                case 3:
                    viewMyEnrollments();    
                    break;
                case 4:
                    dropCourse();
                    break;
                case 5:
                    loggedInStudent = null;
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private static void viewCourses() {
        List<Course> courses = courseDAO.getAllCourses();
        System.out.println("\n--- Available Courses ---");
        for (Course c : courses) {
            System.out.println(c);
        }
    }

    private static void enrollInCourse() {
        viewCourses();
        System.out.print("Enter Course ID to enroll: ");
        int courseId = scanner.nextInt();
        scanner.nextLine();

        if (enrollmentDAO.enrollStudent(loggedInStudent.getStudentId(), courseId)) {
            System.out.println("Enrolled successfully!");
        } else {
            System.out.println("Enrollment failed.");
        }
    }

    private static void viewMyEnrollments() {
        List<Enrollment> enrollments = enrollmentDAO.getEnrollmentsByStudentId(loggedInStudent.getStudentId());
        System.out.println("\n--- My Enrollments ---");
        for (Enrollment e : enrollments) {
            System.out.println("Enroll ID: " + e.getEnrollId() + ", Course: " + e.getCourseName() + ", Date: "
                    + e.getEnrollmentDate());
        }
    }

    private static void dropCourse() {
        viewMyEnrollments();
        System.out.print("Enter Enroll ID to drop: ");
        int enrollId = scanner.nextInt();
        scanner.nextLine();

        if (enrollmentDAO.dropCourse(enrollId)) {
            System.out.println("Course dropped successfully!");
        } else {
            System.out.println("Failed to drop course.");
        }
    }

    private static void adminLogin() {
        System.out.print("Enter Admin Password: ");
        String password = scanner.nextLine();

        // Simple hardcoded check
        if ("admin123".equals(password)) {
            System.out.println("Admin login successful!");
            adminMenu();
        } else {
            System.out.println("Invalid admin password.");
        }
    }

    private static void adminMenu() {
        while (true) {
            System.out.println("\n--- Admin Menu ---");
            System.out.println("1. Add Course");
            System.out.println("2. Update Course");
            System.out.println("3. Delete Course");
            System.out.println("4. View All Students");
            System.out.println("5. View All Enrollments");
            System.out.println("6. Logout");
            System.out.print("Enter choice: ");

            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    addCourse();
                    break;
                case 2:
                    updateCourse();
                    break;
                case 3:
                    deleteCourse();
                    break;
                case 4:
                    viewAllStudents();
                    break;
                case 5:
                    viewAllEnrollments();
                    break;
                case 6:
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private static void addCourse() {
        System.out.print("Enter Course Name: ");
        String name = scanner.nextLine();
        System.out.print("Enter Duration: ");
        String duration = scanner.nextLine();
        System.out.print("Enter Fee: ");
        int fee = scanner.nextInt();
        scanner.nextLine();

        Course course = new Course(name, duration, fee);
        if (courseDAO.addCourse(course)) {
            System.out.println("Course added successfully!");
        } else {
            System.out.println("Failed to add course.");
        }
    }

    private static void updateCourse() {
        viewCourses();
        System.out.print("Enter Course ID to update: ");
        int id = scanner.nextInt();
        scanner.nextLine();

        System.out.print("Enter New Name: ");
        String name = scanner.nextLine();
        System.out.print("Enter New Duration: ");
        String duration = scanner.nextLine();
        System.out.print("Enter New Fee: ");
        int fee = scanner.nextInt();
        scanner.nextLine();

        Course course = new Course(id, name, duration, fee);
        if (courseDAO.updateCourse(course)) {
            System.out.println("Course updated successfully!");
        } else {
            System.out.println("Failed to update course.");
        }
    }

    private static void deleteCourse() {
        viewCourses();
        System.out.print("Enter Course ID to delete: ");
        int id = scanner.nextInt();
        scanner.nextLine();

        if (courseDAO.deleteCourse(id)) {
            System.out.println("Course deleted successfully!");
        } else {
            System.out.println("Failed to delete course.");
        }
    }

    private static void viewAllStudents() {
        List<Student> students = studentDAO.getAllStudents();
        System.out.println("\n--- All Students ---");
        for (Student s : students) {
            System.out.println(s);
        }
    }

    private static void viewAllEnrollments() {
        List<Enrollment> enrollments = enrollmentDAO.getAllEnrollments();
        System.out.println("\n--- All Enrollments ---");
        for (Enrollment e : enrollments) {
            System.out.println("Enroll ID: " + e.getEnrollId() +
                    ", Student: " + e.getStudentName() +
                    ", Course: " + e.getCourseName() +
                    ", Date: " + e.getEnrollmentDate());
        }
    }
}
