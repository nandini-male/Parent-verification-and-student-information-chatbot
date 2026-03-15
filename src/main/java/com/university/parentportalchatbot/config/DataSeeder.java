package com.university.parentportalchatbot.config;

import com.university.parentportalchatbot.model.AcademicNotification;
import com.university.parentportalchatbot.model.FeePayment;
import com.university.parentportalchatbot.model.SemesterRecord;
import com.university.parentportalchatbot.model.Student;
import com.university.parentportalchatbot.model.SubjectRecord;
import com.university.parentportalchatbot.model.YearRecord;
import com.university.parentportalchatbot.repository.AcademicNotificationRepository;
import com.university.parentportalchatbot.repository.FeePaymentRepository;
import com.university.parentportalchatbot.repository.SemesterRecordRepository;
import com.university.parentportalchatbot.repository.StudentRepository;
import com.university.parentportalchatbot.repository.SubjectRecordRepository;
import com.university.parentportalchatbot.repository.YearRecordRepository;
import java.time.LocalDate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataSeeder {

    @Bean
    @ConditionalOnProperty(name = "app.seed-demo-data", havingValue = "true")
    public CommandLineRunner seedData(
            StudentRepository studentRepository,
            SubjectRecordRepository subjectRecordRepository,
            SemesterRecordRepository semesterRecordRepository,
            YearRecordRepository yearRecordRepository,
            FeePaymentRepository feePaymentRepository,
            AcademicNotificationRepository academicNotificationRepository) {

        return args -> {
            // --- Student 1: STU2026001 ---
            Student student1 = studentRepository.findByRegistrationNumber("STU2026001").orElse(null);
            if (student1 == null) {
                student1 = new Student();
                student1.setRegistrationNumber("STU2026001");
                student1.setName("Rahul Sharma");
                student1.setParentPhone("919059166315");
                student1.setOverallAttendance(82.5);
                student1.setCurrentCgpa(8.21);
                student1.setBacklogCount(0);
                student1.setRepeatedSubjects("None");
                student1.setIncompleteSubjects("None");
                student1.setCourseCompletionStatus("On track");
                student1.setPendingFees(12000.0);
                student1.setScholarshipStatus("Merit Scholarship - Active");
                student1 = studentRepository.save(student1);

                createSubject(subjectRecordRepository, student1, "Mathematics", 88.0, 91.0);
                createSubject(subjectRecordRepository, student1, "Physics", 80.0, 78.0);
                createSubject(subjectRecordRepository, student1, "Chemistry", 76.0, 72.0);
                createSubject(subjectRecordRepository, student1, "Computer Science", 86.0, 89.0);

                createSemester(semesterRecordRepository, student1, "Semester 1", 7.95, 81.0);
                createSemester(semesterRecordRepository, student1, "Semester 2", 8.21, 84.0);

                createYear(yearRecordRepository, student1, "Year 1", 8.08);

                createFeePayment(feePaymentRepository, student1, LocalDate.now().minusMonths(2), 45000.0, "PAID");
                createFeePayment(feePaymentRepository, student1, LocalDate.now().minusMonths(1), 38000.0, "PAID");

                createNotification(academicNotificationRepository, student1,
                        "Mid-Sem Exam", "Mid-semester examination starts.", LocalDate.now().plusDays(10));
                createNotification(academicNotificationRepository, student1,
                        "Assignment Deadline", "Data Structures assignment submission.", LocalDate.now().plusDays(5));
            }

            // --- Student 2: STU2026002 ---
            if (studentRepository.findByRegistrationNumber("STU2026002").isEmpty()) {
                Student student2 = new Student();
                student2.setRegistrationNumber("STU2026002");
                student2.setName("Priya Reddy");
                student2.setParentPhone("916303513449");
                student2.setOverallAttendance(78.0);
                student2.setCurrentCgpa(7.85);
                student2.setBacklogCount(1);
                student2.setRepeatedSubjects("None");
                student2.setIncompleteSubjects("Engineering Drawing");
                student2.setCourseCompletionStatus("On track");
                student2.setPendingFees(18000.0);
                student2.setScholarshipStatus("None");
                student2 = studentRepository.save(student2);

                createSubject(subjectRecordRepository, student2, "Mathematics", 75.0, 82.0);
                createSubject(subjectRecordRepository, student2, "Physics", 70.0, 68.0);
                createSubject(subjectRecordRepository, student2, "Chemistry", 82.0, 77.0);
                createSubject(subjectRecordRepository, student2, "Computer Science", 90.0, 93.0);
                createSubject(subjectRecordRepository, student2, "Engineering Drawing", 55.0, 48.0);

                createSemester(semesterRecordRepository, student2, "Semester 1", 7.60, 76.0);
                createSemester(semesterRecordRepository, student2, "Semester 2", 7.85, 80.0);

                createYear(yearRecordRepository, student2, "Year 1", 7.72);

                createFeePayment(feePaymentRepository, student2, LocalDate.now().minusMonths(3), 45000.0, "PAID");
                createFeePayment(feePaymentRepository, student2, LocalDate.now().minusMonths(1), 38000.0, "PENDING");

                createNotification(academicNotificationRepository, student2,
                        "Backlog Exam", "Engineering Drawing backlog exam scheduled.", LocalDate.now().plusDays(15));
                createNotification(academicNotificationRepository, student2,
                        "Fee Reminder", "Semester fee payment due soon.", LocalDate.now().plusDays(7));
            }
        };
    }

    private void createSubject(
            SubjectRecordRepository repository,
            Student student,
            String name,
            double attendance,
            double marks) {
        SubjectRecord subjectRecord = new SubjectRecord();
        subjectRecord.setStudent(student);
        subjectRecord.setSubjectName(name);
        subjectRecord.setAttendancePercentage(attendance);
        subjectRecord.setMarks(marks);
        repository.save(subjectRecord);
    }

    private void createSemester(
            SemesterRecordRepository repository,
            Student student,
            String semesterName,
            double cgpa,
            double attendance) {
        SemesterRecord record = new SemesterRecord();
        record.setStudent(student);
        record.setSemesterName(semesterName);
        record.setCgpa(cgpa);
        record.setAttendancePercentage(attendance);
        repository.save(record);
    }

    private void createYear(YearRecordRepository repository, Student student, String yearName, double cgpa) {
        YearRecord yearRecord = new YearRecord();
        yearRecord.setStudent(student);
        yearRecord.setYearName(yearName);
        yearRecord.setCgpa(cgpa);
        repository.save(yearRecord);
    }

    private void createFeePayment(
            FeePaymentRepository repository,
            Student student,
            LocalDate date,
            double amount,
            String status) {
        FeePayment payment = new FeePayment();
        payment.setStudent(student);
        payment.setPaymentDate(date);
        payment.setAmount(amount);
        payment.setStatus(status);
        repository.save(payment);
    }

    private void createNotification(
            AcademicNotificationRepository repository,
            Student student,
            String title,
            String description,
            LocalDate date) {
        AcademicNotification notification = new AcademicNotification();
        notification.setStudent(student);
        notification.setTitle(title);
        notification.setDescription(description);
        notification.setEventDate(date);
        repository.save(notification);
    }
}
