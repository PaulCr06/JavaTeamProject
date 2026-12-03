package com.example.demo.repository.file;

import com.example.demo.model.University;
import com.example.demo.repository.InFileRepository;
import com.example.demo.repository.UniversityRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("file")
public class FileUniversityRepository extends InFileRepository<University, String> implements UniversityRepository {

    public FileUniversityRepository() {
        super("src/main/resources/data/university.json", University.class, "u");
    }

    public FileUniversityRepository(String filePath) {
        super(filePath, University.class, "u");
    }
}