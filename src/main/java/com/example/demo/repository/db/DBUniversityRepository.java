package com.example.demo.repository.db;

import com.example.demo.model.University;
import com.example.demo.repository.DBRepository;
import com.example.demo.repository.UniversityRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.support.TransactionTemplate;

@Repository
@Profile("mysql")
public class DBUniversityRepository extends DBRepository<University, String> implements UniversityRepository {

    public DBUniversityRepository(TransactionTemplate transactionTemplate) {
        super(transactionTemplate, University.class, "u");
    }
}