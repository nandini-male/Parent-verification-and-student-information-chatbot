package com.university.parentportalchatbot.repository;

import com.university.parentportalchatbot.model.Student;
import com.university.parentportalchatbot.model.SubjectRecord;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubjectRecordRepository extends JpaRepository<SubjectRecord, Long> {

    List<SubjectRecord> findByStudent(Student student);
}
