package com.loopers.domain.material;

import com.loopers.support.auth.Requester;
import com.loopers.support.config.ZaoneProperties;
import com.loopers.support.error.CoreException;
import com.loopers.support.error.ErrorType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZonedDateTime;
import java.util.List;

@RequiredArgsConstructor
@Component
public class MaterialService {

    private final MaterialRepository materialRepository;
    private final ZaoneProperties properties;

    @Transactional
    public MaterialModel register(Requester requester, MaterialContent content, List<String> imageKeys) {
        requester.requireSession();
        return materialRepository.save(new MaterialModel(requester.userId(), requester.guestHash(), content, imageKeys));
    }

    /** 소유권 + 게스트 결과 만료(7일) 확인 */
    @Transactional(readOnly = true)
    public MaterialModel getOwned(Requester requester, Long materialId) {
        requester.requireSession();
        MaterialModel material = materialRepository.find(materialId)
            .orElseThrow(() -> new CoreException(ErrorType.MATERIAL_NOT_FOUND));
        if (!requester.owns(material.getUserId(), material.getGuestToken())) {
            throw new CoreException(ErrorType.RESULT_ACCESS_DENIED);
        }
        if (material.getUserId() == null && isGuestExpired(material.getCreatedAt())) {
            throw new CoreException(ErrorType.GUEST_RESULT_EXPIRED);
        }
        material.getImages().size(); // 트랜잭션 밖에서 사진 목록을 쓰도록 미리 로딩
        return material;
    }

    @Transactional
    public MaterialModel update(Requester requester, Long materialId, MaterialContent content) {
        MaterialModel material = getOwned(requester, materialId);
        material.update(content);
        return material;
    }

    /** 로그인 계정 소유 소재 (내 탐색 기록 API 용) */
    @Transactional(readOnly = true)
    public MaterialModel getOwnedByUser(Long userId, Long materialId) {
        MaterialModel material = materialRepository.find(materialId)
            .orElseThrow(() -> new CoreException(ErrorType.MATERIAL_NOT_FOUND));
        if (!userId.equals(material.getUserId())) {
            throw new CoreException(ErrorType.RESULT_ACCESS_DENIED);
        }
        return material;
    }

    @Transactional(readOnly = true)
    public List<MaterialModel> findByUser(Long userId) {
        return materialRepository.findByUserId(userId);
    }

    @Transactional
    public int transferGuestToUser(String guestHash, Long userId) {
        return materialRepository.transferGuestToUser(guestHash, userId);
    }

    public boolean isGuestExpired(ZonedDateTime createdAt) {
        return createdAt != null && createdAt.isBefore(ZonedDateTime.now().minusDays(properties.guest().ttlDays()));
    }
}
