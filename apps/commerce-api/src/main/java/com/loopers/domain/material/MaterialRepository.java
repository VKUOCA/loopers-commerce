package com.loopers.domain.material;

import java.util.List;
import java.util.Optional;

public interface MaterialRepository {
    MaterialModel save(MaterialModel material);

    Optional<MaterialModel> find(Long id);

    List<MaterialModel> findByUserId(Long userId);

    /** 게스트 토큰으로 만든 소재를 회원 계정으로 이전 */
    int transferGuestToUser(String guestToken, Long userId);
}
