package com.loopers.infrastructure.material;

import com.loopers.domain.material.MaterialModel;
import com.loopers.domain.material.MaterialRepository;
import com.loopers.infrastructure.EntitySaver;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Component
public class MaterialRepositoryImpl implements MaterialRepository {
    private final EntitySaver entitySaver;
    private final MaterialJpaRepository materialJpaRepository;

    @Override
    public MaterialModel save(MaterialModel material) {
        return entitySaver.save(material);
    }

    @Override
    public Optional<MaterialModel> find(Long id) {
        return materialJpaRepository.findById(id);
    }

    @Override
    public List<MaterialModel> findByUserId(Long userId) {
        return materialJpaRepository.findByUserId(userId);
    }

    @Override
    public int transferGuestToUser(String guestToken, Long userId) {
        return materialJpaRepository.transferGuestToUser(guestToken, userId);
    }
}
