package com.example.demo.repository.memory;

import com.example.demo.model.Course;
import com.example.demo.repository.CourseRepository;
import com.example.demo.repository.InMemoryRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("memory")
public class MemoryCourseRepository extends InMemoryRepository<Course, String> implements CourseRepository {

    public MemoryCourseRepository() {
        super("c");
    }
}