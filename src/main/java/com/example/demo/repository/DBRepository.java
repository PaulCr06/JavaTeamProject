package com.example.demo.repository;

import com.example.demo.model.Identifiable;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.hibernate.Hibernate;
import org.springframework.transaction.support.TransactionTemplate;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public abstract class DBRepository<T extends Identifiable<ID>, ID> implements CrudRepository<T, ID> {

    @PersistenceContext
    private EntityManager entityManager;
    private final TransactionTemplate transactionTemplate;
    private final Class<T> entityClass;
    private final String idPrefix;

    public DBRepository(Class<T> entityClass, TransactionTemplate transactionTemplate) {
        this(transactionTemplate, entityClass, "");
    }

    public DBRepository(TransactionTemplate transactionTemplate, Class<T> entityClass, String idPrefix) {
        this.transactionTemplate = transactionTemplate;
        this.entityClass = entityClass;
        this.idPrefix = idPrefix != null ? idPrefix : "";
    }

    private void initializeCollections(T entity) {
        if (entity == null) {
            return;
        }
        Class<?> current = entity.getClass();
        while (current != null && current != Object.class) {
            for (Field field : current.getDeclaredFields()) {
                if (Collection.class.isAssignableFrom(field.getType())) {
                    field.setAccessible(true);
                    try {
                        Object value = field.get(entity);
                        if (value != null) {
                            Hibernate.initialize(value);
                        }
                    } catch (IllegalAccessException ignored) {
                    }
                }
            }
            current = current.getSuperclass();
        }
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
            initializeCollections(entity);
            return entity;
        });
    }

    @Override
    public List<T> findAll() {
        return transactionTemplate.execute(status -> {
            List<T> results = entityManager.createQuery(
                    "SELECT e FROM " + entityClass.getSimpleName() + " e",
                    entityClass
            ).getResultList();
            for (T item : results) {
                initializeCollections(item);
            }
            return results;
        });
    }

    @Override
    public T findById(ID id) {
        if (id == null || (id instanceof String str && str.trim().isEmpty())) {
            return null;
        }
        return transactionTemplate.execute(status -> {
            T found = entityManager.find(entityClass, id);
            initializeCollections(found);
            return found;
        });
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
            T merged = entityManager.merge(entity);
            initializeCollections(merged);
            return merged;
        });
    }
}