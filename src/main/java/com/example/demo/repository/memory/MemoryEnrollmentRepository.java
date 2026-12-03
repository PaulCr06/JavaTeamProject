package com.example.demo.repository.memory;

import com.example.demo.model.Enrollment;
import com.example.demo.repository.EnrollmentRepository;
import com.example.demo.repository.InMemoryRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("memory")
public class MemoryEnrollmentRepository extends InMemoryRepository<Enrollment, String> implements EnrollmentRepository {

    public MemoryEnrollmentRepository() {
        super("e");
    }
}