package com.example.demo.repository.file;

import com.example.demo.model.Student;
import com.example.demo.repository.InFileRepository;
import com.example.demo.repository.StudentRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("file")
public class FileStudentRepository extends InFileRepository<Student, String> implements StudentRepository {

    public FileStudentRepository() {
        super("src/main/resources/data/student.json", Student.class, "");
    }

    public FileStudentRepository(String filePath) {
        super(filePath, Student.class, "");
    }
}