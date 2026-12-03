package com.loopers.domain.upload;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface UploadAssetRepository {
    void save(UploadAsset asset);

    Optional<UploadAsset> find(String assetId);

    void remove(String assetId);

    /** 기준 시각보다 오래된 임시 업로드를 꺼내며 지운다 */
    List<UploadAsset> removeCreatedBefore(Instant threshold);
}
