package com.example.demo.repository.memory;

import com.example.demo.model.Teacher;
import com.example.demo.repository.InMemoryRepository;
import com.example.demo.repository.TeacherRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("memory")
public class MemoryTeacherRepository extends InMemoryRepository<Teacher, String> implements TeacherRepository {

    public MemoryTeacherRepository() {
        super("t");
    }
}