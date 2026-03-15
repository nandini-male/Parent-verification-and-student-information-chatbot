package com.university.parentportalchatbot.repository;

import com.university.parentportalchatbot.model.Student;
import com.university.parentportalchatbot.model.YearRecord;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface YearRecordRepository extends JpaRepository<YearRecord, Long> {

    List<YearRecord> findByStudent(Student student);
}
