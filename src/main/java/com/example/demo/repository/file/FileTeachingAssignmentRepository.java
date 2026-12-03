package com.example.demo.repository.file;

import com.example.demo.model.TeachingAssignment;
import com.example.demo.repository.InFileRepository;
import com.example.demo.repository.TeachingAssignmentRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("file")
public class FileTeachingAssignmentRepository extends InFileRepository<TeachingAssignment, String> implements TeachingAssignmentRepository {

    public FileTeachingAssignmentRepository() {
        super("src/main/resources/data/teachingassignment.json", TeachingAssignment.class, "ta");
    }

    public FileTeachingAssignmentRepository(String filePath) {
        super(filePath, TeachingAssignment.class, "ta");
    }
}