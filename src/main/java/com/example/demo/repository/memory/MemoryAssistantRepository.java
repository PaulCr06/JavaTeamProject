package com.example.demo.repository.memory;

import com.example.demo.model.Assistant;
import com.example.demo.repository.AssistantRepository;
import com.example.demo.repository.InMemoryRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("memory")
public class MemoryAssistantRepository extends InMemoryRepository<Assistant, String> implements AssistantRepository {

    public MemoryAssistantRepository() {
        super("a");
    }
}