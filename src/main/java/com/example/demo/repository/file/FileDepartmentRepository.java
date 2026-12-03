package com.example.demo.repository.file;

import com.example.demo.model.Department;
import com.example.demo.repository.DepartmentRepository;
import com.example.demo.repository.InFileRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("file")
public class FileDepartmentRepository extends InFileRepository<Department, String> implements DepartmentRepository {

    public FileDepartmentRepository() {
        super("src/main/resources/data/department.json", Department.class, "dep");
    }

    public FileDepartmentRepository(String filePath) {
        super(filePath, Department.class, "dep");
    }
}