package com.example.demo.repository.db;

import com.example.demo.model.TeachingAssignment;
import com.example.demo.repository.DBRepository;
import com.example.demo.repository.TeachingAssignmentRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.support.TransactionTemplate;

@Repository
@Profile("mysql")
public class DBTeachingAssignmentRepository extends DBRepository<TeachingAssignment, String> implements TeachingAssignmentRepository {

    public DBTeachingAssignmentRepository(TransactionTemplate transactionTemplate) {
        super(transactionTemplate, TeachingAssignment.class, "ta");
    }
}