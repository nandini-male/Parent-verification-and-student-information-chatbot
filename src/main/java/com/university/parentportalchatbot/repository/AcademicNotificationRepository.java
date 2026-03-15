package com.university.parentportalchatbot.repository;

import com.university.parentportalchatbot.model.AcademicNotification;
import com.university.parentportalchatbot.model.Student;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AcademicNotificationRepository extends JpaRepository<AcademicNotification, Long> {

    List<AcademicNotification> findByStudent(Student student);
}
