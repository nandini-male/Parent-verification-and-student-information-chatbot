package com.university.parentportalchatbot.repository;

import com.university.parentportalchatbot.model.FeePayment;
import com.university.parentportalchatbot.model.Student;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FeePaymentRepository extends JpaRepository<FeePayment, Long> {

    List<FeePayment> findByStudent(Student student);
}
