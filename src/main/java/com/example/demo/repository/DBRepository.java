package com.example.demo.repository;

import com.example.demo.model.Identifiable;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.persistence.EntityManager;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Profile;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.HashMap;
import java.util.Map;

@Profile("db")
public abstract class DBRepository<T extends Identifiable<ID>, ID> implements CrudRepository<T, ID> {


    private final EntityManager entityManager;
    private final TransactionTemplate transactionTemplate;
    private final Class<T> entityClass;
    private final String idPrefix;


    public DBRepository(Class<T> entityClass, EntityManager entityManager, TransactionTemplate transactionTemplate) {
        this(entityManager, transactionTemplate, entityClass, "");
    }

    public DBRepository(EntityManager entityManager, TransactionTemplate transactionTemplate, Class<T> entityClass, String idPrefix) {
        this.entityManager = entityManager;
        this.transactionTemplate = transactionTemplate;

        this.entityClass = entityClass;
        this.idPrefix = idPrefix != null ? idPrefix : "";



    }

    protected void validateId(ID id) {
        if (id == null) {
            throw new IllegalArgumentException("ID must not be null.");
        }
        if (id instanceof String str && str.trim().isEmpty()) {
            throw new IllegalArgumentException("ID must not be empty.");
        }
    }
}
