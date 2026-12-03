package com.example.demo.repository.memory;

import com.example.demo.model.TeachingAssignment;
import com.example.demo.repository.InMemoryRepository;
import com.example.demo.repository.TeachingAssignmentRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("memory")
public class MemoryTeachingAssignmentRepository extends InMemoryRepository<TeachingAssignment, String> implements TeachingAssignmentRepository {

    public MemoryTeachingAssignmentRepository() {
        super("ta");
    }
}