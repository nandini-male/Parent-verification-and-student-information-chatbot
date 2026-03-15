package com.university.parentportalchatbot.service;

import com.university.parentportalchatbot.config.ChatbotProperties;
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
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class StudentInfoService {

    private final StudentRepository studentRepository;
    private final SubjectRecordRepository subjectRecordRepository;
    private final SemesterRecordRepository semesterRecordRepository;
    private final YearRecordRepository yearRecordRepository;
    private final FeePaymentRepository feePaymentRepository;
    private final AcademicNotificationRepository notificationRepository;
    private final ChatbotProperties chatbotProperties;

    public StudentInfoService(
            StudentRepository studentRepository,
            SubjectRecordRepository subjectRecordRepository,
            SemesterRecordRepository semesterRecordRepository,
            YearRecordRepository yearRecordRepository,
            FeePaymentRepository feePaymentRepository,
            AcademicNotificationRepository notificationRepository,
            ChatbotProperties chatbotProperties) {
        this.studentRepository = studentRepository;
        this.subjectRecordRepository = subjectRecordRepository;
        this.semesterRecordRepository = semesterRecordRepository;
        this.yearRecordRepository = yearRecordRepository;
        this.feePaymentRepository = feePaymentRepository;
        this.notificationRepository = notificationRepository;
        this.chatbotProperties = chatbotProperties;
    }

    public Optional<Student> findStudentByRegistrationNumber(String registrationNumber) {
        return studentRepository.findByRegistrationNumber(registrationNumber);
    }

    public boolean isParentAuthorized(Student student, String fromPhone) {
        return normalizePhone(student.getParentPhone()).equals(normalizePhone(fromPhone));
    }

    public String attendanceSummary(Student student) {
        List<SubjectRecord> subjects = subjectRecordRepository.findByStudent(student);
        String subjectLines = subjects.stream()
                .map(record -> String.format("- %s: %.1f%%", record.getSubjectName(), safeNumber(record.getAttendancePercentage())))
                .collect(Collectors.joining("\n"));

        List<SemesterRecord> semesters = semesterRecordRepository.findByStudent(student);
        String semLines = semesters.stream()
                .map(record -> String.format("- %s: %.1f%%", record.getSemesterName(), safeNumber(record.getAttendancePercentage())))
                .collect(Collectors.joining("\n"));

        String lowAttendanceAlert = safeNumber(student.getOverallAttendance()) < 75.0
                ? "Low attendance alert: Attendance is below 75%."
                : "Attendance status: Good standing.";

        return String.format(
                "Attendance Report (%s)\nOverall attendance: %.1f%%\n\nSubject-wise attendance:\n%s\n\nSemester-wise attendance:\n%s\n\n%s",
                student.getRegistrationNumber(),
                safeNumber(student.getOverallAttendance()),
                emptyIfBlank(subjectLines, "No subject records available."),
                emptyIfBlank(semLines, "No semester records available."),
                lowAttendanceAlert
        );
    }

    public String academicStatusSummary(Student student) {
        return String.format(
                "Academic Status (%s)\nBacklogs: %d\nRepeated subjects: %s\nIncomplete subjects: %s\nCourse completion: %s",
                student.getRegistrationNumber(),
                safeInt(student.getBacklogCount()),
                emptyIfBlank(student.getRepeatedSubjects(), "None"),
                emptyIfBlank(student.getIncompleteSubjects(), "None"),
                emptyIfBlank(student.getCourseCompletionStatus(), "Not available")
        );
    }

    public String performanceSummary(Student student) {
        List<YearRecord> years = yearRecordRepository.findByStudent(student);
        List<SemesterRecord> semesters = semesterRecordRepository.findByStudent(student);
        List<SubjectRecord> subjects = subjectRecordRepository.findByStudent(student);

        String yearLines = years.stream()
                .map(record -> String.format("- %s: %.2f", record.getYearName(), safeNumber(record.getCgpa())))
                .collect(Collectors.joining("\n"));

        String semesterLines = semesters.stream()
                .map(record -> String.format("- %s: %.2f", record.getSemesterName(), safeNumber(record.getCgpa())))
                .collect(Collectors.joining("\n"));

        String subjectMarks = subjects.stream()
                .map(record -> String.format("- %s: %.1f", record.getSubjectName(), safeNumber(record.getMarks())))
                .collect(Collectors.joining("\n"));

        return String.format(
                "Academic Performance (%s)\nCurrent CGPA: %.2f\n\nYear-wise CGPA:\n%s\n\nSemester-wise CGPA:\n%s\n\nSubject-wise marks:\n%s",
                student.getRegistrationNumber(),
                safeNumber(student.getCurrentCgpa()),
                emptyIfBlank(yearLines, "No year-wise data available."),
                emptyIfBlank(semesterLines, "No semester-wise data available."),
                emptyIfBlank(subjectMarks, "No marks data available.")
        );
    }

    public String notificationsSummary(Student student) {
        List<AcademicNotification> notifications = notificationRepository.findByStudent(student);

        String notificationLines = notifications.stream()
                .sorted(Comparator.comparing(AcademicNotification::getEventDate, Comparator.nullsLast(Comparator.naturalOrder())))
                .map(item -> String.format("- %s (%s): %s", item.getTitle(), item.getEventDate(), item.getDescription()))
                .collect(Collectors.joining("\n"));

        return "Academic Notifications\n" + emptyIfBlank(notificationLines, "No upcoming academic notifications.");
    }

    public String feesSummary(Student student) {
        List<FeePayment> feePayments = feePaymentRepository.findByStudent(student);

        String history = feePayments.stream()
                .sorted(Comparator.comparing(FeePayment::getPaymentDate, Comparator.nullsLast(Comparator.reverseOrder())))
                .map(item -> String.format("- %s: INR %.2f (%s)", item.getPaymentDate(), safeNumber(item.getAmount()), emptyIfBlank(item.getStatus(), "UNKNOWN")))
                .collect(Collectors.joining("\n"));

        String feeStatus = safeNumber(student.getPendingFees()) > 0
                ? "Pending fees: INR " + String.format("%.2f", safeNumber(student.getPendingFees()))
                : "Fee status: No pending dues.";

        return String.format(
                "Financial Information (%s)\n%s\nScholarship: %s\n\nPayment History:\n%s",
                student.getRegistrationNumber(),
                feeStatus,
                emptyIfBlank(student.getScholarshipStatus(), "Not available"),
                emptyIfBlank(history, "No payment history available.")
        );
    }

    public String contactsSummary() {
        return String.format(
                "Communication Support\nFaculty contact: %s\nClass advisor: %s\nAcademic office: %s",
                emptyIfBlank(chatbotProperties.getFacultyContact(), "Not configured"),
                emptyIfBlank(chatbotProperties.getAdvisorContact(), "Not configured"),
                emptyIfBlank(chatbotProperties.getAdminContact(), "Not configured")
        );
    }

    public String insightsSummary(Student student) {
        List<SubjectRecord> subjects = subjectRecordRepository.findByStudent(student);
        if (subjects.isEmpty()) {
            return "Performance Insights\nNo subject data available to generate insights.";
        }

        SubjectRecord strong = subjects.stream()
                .max(Comparator.comparing(record -> safeNumber(record.getMarks())))
                .orElse(null);

        SubjectRecord weak = subjects.stream()
                .min(Comparator.comparing(record -> safeNumber(record.getMarks())))
                .orElse(null);

        String suggestion = safeNumber(student.getOverallAttendance()) < 75
                ? "Improve attendance to at least 80% and prioritize weak subject revision each week."
                : "Maintain consistent performance and focus on score improvements in weak subjects.";

        return String.format(
                "Performance Insights\nStrong subject: %s (%.1f)\nWeak subject: %s (%.1f)\nSuggestion: %s",
                strong != null ? strong.getSubjectName() : "N/A",
                strong != null ? safeNumber(strong.getMarks()) : 0,
                weak != null ? weak.getSubjectName() : "N/A",
                weak != null ? safeNumber(weak.getMarks()) : 0,
                suggestion
        );
    }

    public String helpMenu() {
        return "Choose an option by number or command:\n"
                + "1. ATTENDANCE\n"
                + "2. STATUS\n"
                + "3. PERFORMANCE\n"
                + "4. NOTIFICATIONS\n"
                + "5. FEES\n"
                + "6. CONTACTS\n"
                + "7. INSIGHTS\n"
                + "8. HELP\n"
                + "9. LOGOUT";
    }

    private String normalizePhone(String phone) {
        if (phone == null) {
            return "";
        }
        return phone.replaceAll("[^0-9]", "");
    }

    private String emptyIfBlank(String value, String fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        return value;
    }

    private double safeNumber(Double value) {
        return value == null ? 0.0 : value;
    }

    private int safeInt(Integer value) {
        return value == null ? 0 : value;
    }
}
