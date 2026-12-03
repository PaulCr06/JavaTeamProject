package com.example.demo.repository.file;

import com.example.demo.model.Assistant;
import com.example.demo.repository.AssistantRepository;
import com.example.demo.repository.InFileRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("file")
public class FileAssistantRepository extends InFileRepository<Assistant, String> implements AssistantRepository {

    public FileAssistantRepository() {
        super("src/main/resources/data/assistant.json", Assistant.class, "a");
    }

    public FileAssistantRepository(String filePath) {
        super(filePath, Assistant.class, "a");
    }
}