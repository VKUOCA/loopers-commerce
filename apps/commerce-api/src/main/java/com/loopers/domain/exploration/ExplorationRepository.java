package com.loopers.domain.exploration;

import java.util.List;
import java.util.Optional;

public interface ExplorationRepository {
    ExplorationModel save(ExplorationModel exploration);

    Optional<ExplorationModel> find(Long id);

    /** 내 기록: user_id 일치 + saved_at 있음 + deleted_at 없음 */
    List<ExplorationModel> findSavedByUser(Long userId);

    /** 소재의 미삭제 탐색 */
    List<ExplorationModel> findAliveByMaterial(Long materialId);

    int transferGuestToUser(String guestToken, Long userId);
}
