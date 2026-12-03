package com.loopers.infrastructure.exploration;

import com.loopers.domain.exploration.ExplorationModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ExplorationJpaRepository extends JpaRepository<ExplorationModel, Long> {

    @Query("select e from ExplorationModel e join fetch e.material "
        + "where e.userId = :userId and e.savedAt is not null and e.deletedAt is null")
    List<ExplorationModel> findSavedByUser(@Param("userId") Long userId);

    @Query("select e from ExplorationModel e where e.material.id = :materialId and e.deletedAt is null")
    List<ExplorationModel> findAliveByMaterial(@Param("materialId") Long materialId);

    @Modifying(clearAutomatically = true)
    @Query("update ExplorationModel e set e.userId = :userId, e.guestToken = null "
        + "where e.guestToken = :guestToken and e.userId is null")
    int transferGuestToUser(@Param("guestToken") String guestToken, @Param("userId") Long userId);
}
