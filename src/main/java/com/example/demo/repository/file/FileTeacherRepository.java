package com.example.demo.repository.file;

import com.example.demo.model.Teacher;
import com.example.demo.repository.InFileRepository;
import com.example.demo.repository.TeacherRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("file")
public class FileTeacherRepository extends InFileRepository<Teacher, String> implements TeacherRepository {

    public FileTeacherRepository() {
        super("src/main/resources/data/teacher.json", Teacher.class, "t");
    }

    public FileTeacherRepository(String filePath) {
        super(filePath, Teacher.class, "t");
    }
}