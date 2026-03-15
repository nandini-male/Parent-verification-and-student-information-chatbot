package com.university.parentportalchatbot.repository;

import com.university.parentportalchatbot.model.SemesterRecord;
import com.university.parentportalchatbot.model.Student;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SemesterRecordRepository extends JpaRepository<SemesterRecord, Long> {

    List<SemesterRecord> findByStudent(Student student);
}
