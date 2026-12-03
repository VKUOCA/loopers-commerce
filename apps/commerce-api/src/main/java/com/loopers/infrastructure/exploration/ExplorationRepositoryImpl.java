package com.loopers.infrastructure.exploration;

import com.loopers.domain.exploration.ExplorationModel;
import com.loopers.domain.exploration.ExplorationRepository;
import com.loopers.infrastructure.EntitySaver;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Component
public class ExplorationRepositoryImpl implements ExplorationRepository {
    private final EntitySaver entitySaver;
    private final ExplorationJpaRepository explorationJpaRepository;

    @Override
    public ExplorationModel save(ExplorationModel exploration) {
        return entitySaver.save(exploration);
    }

    @Override
    public Optional<ExplorationModel> find(Long id) {
        return explorationJpaRepository.findById(id);
    }

    @Override
    public List<ExplorationModel> findSavedByUser(Long userId) {
        return explorationJpaRepository.findSavedByUser(userId);
    }

    @Override
    public List<ExplorationModel> findAliveByMaterial(Long materialId) {
        return explorationJpaRepository.findAliveByMaterial(materialId);
    }

    @Override
    public int transferGuestToUser(String guestToken, Long userId) {
        return explorationJpaRepository.transferGuestToUser(guestToken, userId);
    }
}
