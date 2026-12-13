package com.example.demo.repository.db;

import com.example.demo.model.Student;
import com.example.demo.repository.DBRepository;
import com.example.demo.repository.StudentRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.support.TransactionTemplate;

@Repository
@Profile("mysql")
public class DBStudentRepository extends DBRepository<Student, String> implements StudentRepository {

    public DBStudentRepository(TransactionTemplate transactionTemplate) {
        super(transactionTemplate, Student.class, "");
    }
}