package com.library.common.repository;

import java.util.List;

public interface CrudRepository<T, ID> {
    void save(T entity);

    T findById(ID id);

    List<T> findAll();

    default void update(T entity) {
        throw new UnsupportedOperationException("update() no implementado.");
    }

    default void delete(ID id) {
        throw new UnsupportedOperationException("delete() no implementado.");
    }

    default boolean existsById(ID id) {
        throw new UnsupportedOperationException("existsById() no implementado.");
    }

    default List<T> findAll(int offset, int limit) {
        throw new UnsupportedOperationException("Paginación simple no implementada.");
    }

    default List<T> findAll(int offset, int limit, String sortBy, String sortDirection) {
        throw new UnsupportedOperationException("Paginación con ordenamiento no implementada.");
    }

    default List<T> findAll(int offset, int limit, String sortBy, String sortDirection, String search) {
        throw new UnsupportedOperationException("Búsqueda avanzada no implementada.");
    }

    default long countAll() {
        throw new UnsupportedOperationException("countAll() no implementado.");
    }

    default long countAll(String search) {
        throw new UnsupportedOperationException("countAll(String search) no implementado.");
    }
}