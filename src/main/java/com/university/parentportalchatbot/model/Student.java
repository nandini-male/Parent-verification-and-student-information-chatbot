package com.university.parentportalchatbot.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "registration_number", nullable = false, unique = true)
    private String registrationNumber;

    @Column(nullable = false)
    private String name;

    @Column(name = "parent_phone", nullable = false)
    private String parentPhone;

    @Column(name = "overall_attendance")
    private Double overallAttendance;

    @Column(name = "current_cgpa")
    private Double currentCgpa;

    @Column(name = "backlog_count")
    private Integer backlogCount;

    @Column(name = "repeated_subjects")
    private String repeatedSubjects;

    @Column(name = "incomplete_subjects")
    private String incompleteSubjects;

    @Column(name = "course_completion_status")
    private String courseCompletionStatus;

    @Column(name = "pending_fees")
    private Double pendingFees;

    @Column(name = "scholarship_status")
    private String scholarshipStatus;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getParentPhone() {
        return parentPhone;
    }

    public void setParentPhone(String parentPhone) {
        this.parentPhone = parentPhone;
    }

    public Double getOverallAttendance() {
        return overallAttendance;
    }

    public void setOverallAttendance(Double overallAttendance) {
        this.overallAttendance = overallAttendance;
    }

    public Double getCurrentCgpa() {
        return currentCgpa;
    }

    public void setCurrentCgpa(Double currentCgpa) {
        this.currentCgpa = currentCgpa;
    }

    public Integer getBacklogCount() {
        return backlogCount;
    }

    public void setBacklogCount(Integer backlogCount) {
        this.backlogCount = backlogCount;
    }

    public String getRepeatedSubjects() {
        return repeatedSubjects;
    }

    public void setRepeatedSubjects(String repeatedSubjects) {
        this.repeatedSubjects = repeatedSubjects;
    }

    public String getIncompleteSubjects() {
        return incompleteSubjects;
    }

    public void setIncompleteSubjects(String incompleteSubjects) {
        this.incompleteSubjects = incompleteSubjects;
    }

    public String getCourseCompletionStatus() {
        return courseCompletionStatus;
    }

    public void setCourseCompletionStatus(String courseCompletionStatus) {
        this.courseCompletionStatus = courseCompletionStatus;
    }

    public Double getPendingFees() {
        return pendingFees;
    }

    public void setPendingFees(Double pendingFees) {
        this.pendingFees = pendingFees;
    }

    public String getScholarshipStatus() {
        return scholarshipStatus;
    }

    public void setScholarshipStatus(String scholarshipStatus) {
        this.scholarshipStatus = scholarshipStatus;
    }
}
