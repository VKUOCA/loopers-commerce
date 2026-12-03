package com.loopers.infrastructure;

import com.loopers.domain.BaseEntity;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * BaseEntity 의 id 기본값이 0L 이라 Spring Data save() 는 새 엔티티도 merge 로 처리한다.
 * merge 는 사본을 만들어 원본 인스턴스·하위 컬렉션에 id 가 안 채워지므로,
 * 새 엔티티는 persist, 이미 영속 상태면 flush 만 한다.
 */
@RequiredArgsConstructor
@Repository
public class EntitySaver {

    private final EntityManager entityManager;

    public <T extends BaseEntity> T save(T entity) {
        Long id = entity.getId();
        if (id == null || id == 0L) {
            entityManager.persist(entity);
        } else if (!entityManager.contains(entity)) {
            T merged = entityManager.merge(entity);
            entityManager.flush();
            return merged;
        }
        entityManager.flush();
        return entity;
    }
}
