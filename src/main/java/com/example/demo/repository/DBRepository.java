package com.example.demo.repository;

import com.example.demo.model.Identifiable;
import jakarta.persistence.EntityManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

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

    @Override
    @SuppressWarnings("unchecked")
    public ID generateNextId() {
        List<T> all = findAll();
        Set<ID> existingIds = new HashSet<>();
        long max = 0;

        for (T item : all) {
            ID id = item.getId();
            if (id == null) continue;
            existingIds.add(id);

            String str = id.toString().trim();
            if (!idPrefix.isEmpty() && str.toLowerCase().startsWith(idPrefix.toLowerCase())) {
                String numPart = str.substring(idPrefix.length());
                try {
                    long val = Long.parseLong(numPart);
                    if (val > max) max = val;
                } catch (NumberFormatException ignored) {}
            }
            try {
                long val = Long.parseLong(str);
                if (val > max) max = val;
            } catch (NumberFormatException ignored) {}
        }

        long next = max + 1;
        while (true) {
            String candidateStr = idPrefix + next;
            ID candidate = (ID) candidateStr;
            if (!existingIds.contains(candidate)) {
                return candidate;
            }
            next++;
        }
    }

    @Override
    public T save(T entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Entity must not be null.");
        }
        return transactionTemplate.execute(status -> {
            if (entity.getId() == null || (entity.getId() instanceof String str && str.trim().isEmpty())) {
                entity.setId(generateNextId());
            } else {
                validateId(entity.getId());
                if (entityManager.find(entityClass, entity.getId()) != null) {
                    throw new IllegalArgumentException("Entity with ID '" + entity.getId() + "' already exists.");
                }
            }
            entityManager.persist(entity);
            return entity;
        });
    }

    @Override
    public List<T> findAll() {
        return entityManager.createQuery(
                "SELECT e FROM " + entityClass.getSimpleName() + " e",
                entityClass
        ).getResultList();
    }

    @Override
    public T findById(ID id) {
        if (id == null || (id instanceof String str && str.trim().isEmpty())) {
            return null;
        }
        return entityManager.find(entityClass, id);
    }

    @Override
    public void delete(ID id) {
        if (id == null || (id instanceof String str && str.trim().isEmpty())) {
            return;
        }
        transactionTemplate.executeWithoutResult(status -> {
            T existing = entityManager.find(entityClass, id);
            if (existing != null) {
                entityManager.remove(existing);
            }
        });
    }

    @Override
    public T update(T entity) {
        if (entity == null || entity.getId() == null) {
            return null;
        }
        validateId(entity.getId());
        return transactionTemplate.execute(status -> {
            T existing = entityManager.find(entityClass, entity.getId());
            if (existing == null) {
                return null;
            }
            return entityManager.merge(entity);
        });
    }
}