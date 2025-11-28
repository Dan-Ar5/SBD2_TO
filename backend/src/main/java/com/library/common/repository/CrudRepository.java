package com.library.common.repository;

import java.util.List;

public interface CrudRepository<T, ID> {
    void save(T entity);

    void update(T entity);

    void delete(ID id);

    T findById(ID id);

    List<T> findAll();

    List<T> findAll(int offset, int limit);

    List<T> findAll(int offset, int limit, String sortBy, String sortDirection);

    List<T> findAll(int offset, int limit, String sortBy, String sortDirection, String search);

    boolean existsById(ID id);

    long countAll();

    long countAll(String search);
}