package com.loopers.infrastructure.upload;

import com.loopers.domain.upload.UploadAsset;
import com.loopers.domain.upload.UploadAssetRepository;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** 단일 서버(MVP)용. 서버를 늘리면 Redis 구현으로 교체 */
@Component
public class InMemoryUploadAssetRepository implements UploadAssetRepository {

    private final Map<String, UploadAsset> assets = new ConcurrentHashMap<>();

    @Override
    public void save(UploadAsset asset) {
        assets.put(asset.getAssetId(), asset);
    }

    @Override
    public Optional<UploadAsset> find(String assetId) {
        return Optional.ofNullable(assets.get(assetId));
    }

    @Override
    public void remove(String assetId) {
        assets.remove(assetId);
    }

    @Override
    public List<UploadAsset> removeCreatedBefore(Instant threshold) {
        List<UploadAsset> removed = new ArrayList<>();
        assets.values().removeIf(a -> {
            if (a.getCreatedAt().isBefore(threshold)) {
                removed.add(a);
                return true;
            }
            return false;
        });
        return removed;
    }
}
