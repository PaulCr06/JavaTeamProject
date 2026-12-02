package com.example.demo.repository.memory;

import com.example.demo.model.Student;
import com.example.demo.repository.InMemoryRepository;
import com.example.demo.repository.StudentRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("memory")
public class MemoryStudentRepository extends InMemoryRepository<Student, String> implements StudentRepository {

    public MemoryStudentRepository() {
        super("");
    }
}