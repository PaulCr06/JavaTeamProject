package com.example.demo.repository.db;

import com.example.demo.model.Department;
import com.example.demo.repository.DBRepository;
import com.example.demo.repository.DepartmentRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.support.TransactionTemplate;

@Repository
@Profile("mysql")
public class DBDepartmentRepository extends DBRepository<Department, String> implements DepartmentRepository {

    public DBDepartmentRepository(TransactionTemplate transactionTemplate) {
        super(transactionTemplate, Department.class, "dep");
    }
}