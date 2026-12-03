package com.example.demo.repository.file;

import com.example.demo.model.Enrollment;
import com.example.demo.repository.EnrollmentRepository;
import com.example.demo.repository.InFileRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("file")
public class FileEnrollmentRepository extends InFileRepository<Enrollment, String> implements EnrollmentRepository {

    public FileEnrollmentRepository() {
        super("src/main/resources/data/enrollment.json", Enrollment.class, "e");
    }

    public FileEnrollmentRepository(String filePath) {
        super(filePath, Enrollment.class, "e");
    }
}