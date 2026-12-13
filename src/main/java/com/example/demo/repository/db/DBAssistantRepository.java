package com.example.demo.repository.db;

import com.example.demo.model.Assistant;
import com.example.demo.repository.AssistantRepository;
import com.example.demo.repository.DBRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.support.TransactionTemplate;

@Repository
@Profile("mysql")
public class DBAssistantRepository extends DBRepository<Assistant, String> implements AssistantRepository {

    public DBAssistantRepository(TransactionTemplate transactionTemplate) {
        super(transactionTemplate, Assistant.class, "a");
    }
}