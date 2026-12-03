package com.loopers.infrastructure.material;

import com.loopers.domain.material.MaterialModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MaterialJpaRepository extends JpaRepository<MaterialModel, Long> {

    List<MaterialModel> findByUserId(Long userId);

    @Modifying(clearAutomatically = true)
    @Query("update MaterialModel m set m.userId = :userId, m.guestToken = null "
        + "where m.guestToken = :guestToken and m.userId is null")
    int transferGuestToUser(@Param("guestToken") String guestToken, @Param("userId") Long userId);
}
