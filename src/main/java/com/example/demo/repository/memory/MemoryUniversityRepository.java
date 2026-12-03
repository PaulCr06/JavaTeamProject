package com.example.demo.repository.memory;

import com.example.demo.model.University;
import com.example.demo.repository.InMemoryRepository;
import com.example.demo.repository.UniversityRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("memory")
public class MemoryUniversityRepository extends InMemoryRepository<University, String> implements UniversityRepository {

    public MemoryUniversityRepository() {
        super("u");
    }
}