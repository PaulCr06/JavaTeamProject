package com.example.demo.repository.db;

import com.example.demo.model.Course;
import com.example.demo.repository.CourseRepository;
import com.example.demo.repository.DBRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.support.TransactionTemplate;

@Repository
@Profile("mysql")
public class DBCourseRepository extends DBRepository<Course, String> implements CourseRepository {

    public DBCourseRepository(TransactionTemplate transactionTemplate) {
        super(transactionTemplate, Course.class, "c");
    }
}