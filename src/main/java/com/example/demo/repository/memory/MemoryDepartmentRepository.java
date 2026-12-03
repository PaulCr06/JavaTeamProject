package com.example.demo.repository.memory;

import com.example.demo.model.Department;
import com.example.demo.repository.DepartmentRepository;
import com.example.demo.repository.InMemoryRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("memory")
public class MemoryDepartmentRepository extends InMemoryRepository<Department, String> implements DepartmentRepository {

    public MemoryDepartmentRepository() {
        super("dep");
    }
}