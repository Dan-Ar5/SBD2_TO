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

    boolean existsById(ID id);
}