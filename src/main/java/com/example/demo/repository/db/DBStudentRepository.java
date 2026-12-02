package com.example.demo.repository.db;

import com.example.demo.model.Student;
import com.example.demo.repository.DBRepository;
import com.example.demo.repository.StudentRepository;
import jakarta.persistence.EntityManager;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.support.TransactionTemplate;

@Repository
@Profile("db")
public class DBStudentRepository extends DBRepository<Student, String> implements StudentRepository {

    public DBStudentRepository(EntityManager entityManager, TransactionTemplate transactionTemplate) {
        super(entityManager, transactionTemplate, Student.class, "");
    }
}