package com.example.demo.repository;

import com.example.demo.config.StorageMode;
import com.example.demo.config.StorageModeManager;

import java.util.List;

public abstract class RoutingRepository<T, ID> implements CrudRepository<T, ID> {

    private final StorageModeManager modeManager;
    private final CrudRepository<T, ID> fileRepository;
    private final CrudRepository<T, ID> memoryRepository;
    private final CrudRepository<T, ID> dbRepository;

    protected RoutingRepository(StorageModeManager modeManager,
                                CrudRepository<T, ID> fileRepository,
                                CrudRepository<T, ID> memoryRepository,
                                CrudRepository<T, ID> dbRepository) {
        this.modeManager = modeManager;
        this.fileRepository = fileRepository;
        this.memoryRepository = memoryRepository;
        this.dbRepository = dbRepository;
    }

    private CrudRepository<T, ID> activeRepository() {
        StorageMode mode = modeManager.getCurrentMode();
        return switch (mode) {
            case FILE -> fileRepository;
            case MEMORY -> memoryRepository;
            case MYSQL -> {
                if (dbRepository == null) {
                    throw new IllegalStateException("MySQL storage mode is not active in the current Spring profile.");
                }
                yield dbRepository;
            }
        };
    }

    @Override
    public T save(T entity) {
        return activeRepository().save(entity);
    }

    @Override
    public List<T> findAll() {
        return activeRepository().findAll();
    }

    @Override
    public T findById(ID id) {
        return activeRepository().findById(id);
    }

    @Override
    public void delete(ID id) {
        activeRepository().delete(id);
    }

    @Override
    public T update(T entity) {
        return activeRepository().update(entity);
    }

    @Override
    public ID generateNextId() {
        return activeRepository().generateNextId();
    }
}