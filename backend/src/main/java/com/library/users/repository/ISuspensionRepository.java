package com.library.users.repository;

import java.util.List;
import com.library.common.repository.CrudRepository;
import com.library.users.dto.SuspensionDTO;
import com.library.users.model.Suspension;

public interface ISuspensionRepository extends CrudRepository<Suspension, Long> {

    List<SuspensionDTO> findByUserId(long userId);

    void save(long userId, long adminId, String reason);
}