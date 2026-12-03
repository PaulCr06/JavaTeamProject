package com.example.demo.repository.file;

import com.example.demo.model.Course;
import com.example.demo.repository.CourseRepository;
import com.example.demo.repository.InFileRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("file")
public class FileCourseRepository extends InFileRepository<Course, String> implements CourseRepository {

    public FileCourseRepository() {
        super("src/main/resources/data/course.json", Course.class, "c");
    }

    public FileCourseRepository(String filePath) {
        super(filePath, Course.class, "c");
    }
}