package com.library.users.repository;

import com.library.common.repository.CrudRepository;
import com.library.users.model.User;

public interface IUserRepository extends CrudRepository<User, Long> {
    boolean existsByDni(String dni);

    boolean existsByEmail(String email);

    User findByDni(String dni);

    User findByEmail(String email);

    long countAll();
}