package com.example.demo.repository.db;

import com.example.demo.model.Enrollment;
import com.example.demo.repository.DBRepository;
import com.example.demo.repository.EnrollmentRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.support.TransactionTemplate;

@Repository
@Profile("mysql")
public class DBEnrollmentRepository extends DBRepository<Enrollment, String> implements EnrollmentRepository {

    public DBEnrollmentRepository(TransactionTemplate transactionTemplate) {
        super(transactionTemplate, Enrollment.class, "e");
    }
}