package com.courseregistration.model;

import java.sql.Date;

public class Enrollment {
    private int enrollId;
    private int studentId;
    private int courseId;
    private Date enrollmentDate;

    // Optional: Include Student and Course objects for full details
    private String studentName;
    private String courseName;

    public Enrollment() {
    }

    public Enrollment(int enrollId, int studentId, int courseId, Date enrollmentDate) {
        this.enrollId = enrollId;
        this.studentId = studentId;
        this.courseId = courseId;
        this.enrollmentDate = enrollmentDate;
    }

    public int getEnrollId() {
        return enrollId;
    }

    public void setEnrollId(int enrollId) {
        this.enrollId = enrollId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public int getCourseId() {
        return courseId;
    }

    public void setCourseId(int courseId) {
        this.courseId = courseId;
    }

    public Date getEnrollmentDate() {
        return enrollmentDate;
    }

    public void setEnrollmentDate(Date enrollmentDate) {
        this.enrollmentDate = enrollmentDate;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    @Override
    public String toString() {
        return "Enrollment [EnrollID=" + enrollId + ", StudentID=" + studentId + ", CourseID=" + courseId + ", Date="
                + enrollmentDate + "]";
    }
}
