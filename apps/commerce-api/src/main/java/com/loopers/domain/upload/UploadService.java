package com.loopers.domain.upload;

import com.loopers.domain.storage.FileStorage;
import com.loopers.support.auth.Requester;
import com.loopers.support.error.CoreException;
import com.loopers.support.error.ErrorType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 사진 업로드 (명세 202·203). S3 presigned PUT 으로 FE 가 직접 올리고, 완료 확인 때 실제 파일을 검사한다.
 */
@Slf4j
@RequiredArgsConstructor
@Component
public class UploadService {

    public static final long MAX_BYTES = 10L * 1024 * 1024; // 10MiB
    public static final Duration UPLOAD_URL_TTL = Duration.ofSeconds(300);
    private static final Duration ASSET_TTL = Duration.ofDays(7);

    private final UploadAssetRepository uploadAssetRepository;
    private final FileStorage fileStorage;

    public record Prepared(UploadAsset asset, String uploadUrl) {
    }

    public Prepared prepare(Requester requester, String contentType, long sizeBytes) {
        requester.requireSession();
        String type = contentType == null ? "" : contentType.trim().toLowerCase();
        String ext = switch (type) {
            case "image/jpeg", "image/jpg" -> "jpg";
            case "image/png" -> "png";
            default -> throw new CoreException(ErrorType.INVALID_IMAGE_FORMAT);
        };
        if (sizeBytes < 1) {
            throw new CoreException(ErrorType.INVALID_MATERIAL_INPUT, "sizeBytes를 확인해 주세요.");
        }
        if (sizeBytes > MAX_BYTES) {
            throw new CoreException(ErrorType.IMAGE_TOO_LARGE);
        }
        String normalized = "jpg".equals(ext) ? "image/jpeg" : "image/png";
        String assetId = "ast_" + UUID.randomUUID().toString().replace("-", "");
        String key = "uploads/" + UUID.randomUUID() + "." + ext;
        UploadAsset asset = new UploadAsset(assetId, key, requester.userId(), requester.guestHash(), normalized, sizeBytes);
        uploadAssetRepository.save(asset);
        return new Prepared(asset, fileStorage.presignPut(key, normalized, UPLOAD_URL_TTL));
    }

    /** 메타데이터를 믿지 않고 실제 객체 존재·크기·매직 넘버를 확인. 실패한 파일은 지운다 */
    public UploadAsset complete(Requester requester, String assetId) {
        requester.requireSession();
        UploadAsset asset = uploadAssetRepository.find(assetId)
            .orElseThrow(() -> new CoreException(ErrorType.UPLOAD_NOT_FOUND));
        if (!asset.ownedBy(requester)) {
            throw new CoreException(ErrorType.RESULT_ACCESS_DENIED);
        }
        if (asset.isUploaded()) {
            return asset;
        }
        Optional<FileStorage.ObjectInfo> info = fileStorage.head(asset.getKey());
        if (info.isEmpty()) {
            throw new CoreException(ErrorType.UPLOAD_NOT_FOUND);
        }
        long size = info.get().sizeBytes();
        if (size > MAX_BYTES) {
            discard(asset);
            throw new CoreException(ErrorType.IMAGE_TOO_LARGE);
        }
        String actualType = FileStorage.sniffImageType(fileStorage.readPrefix(asset.getKey(), 16));
        if (actualType == null || size < 1) {
            discard(asset);
            throw new CoreException(ErrorType.INVALID_IMAGE_FORMAT);
        }
        asset.markUploaded(actualType, size);
        return asset;
    }

    /** 소재 등록에 쓸 사진: 업로드 완료 + 본인 소유 확인 후 S3 key 반환 */
    public List<String> resolveKeys(Requester requester, List<String> assetIds) {
        if (assetIds == null || assetIds.isEmpty()) {
            throw new CoreException(ErrorType.INVALID_MATERIAL_INPUT, "사진을 1장 이상 올려 주세요.");
        }
        if (new HashSet<>(assetIds).size() != assetIds.size()) {
            throw new CoreException(ErrorType.INVALID_MATERIAL_INPUT, "같은 사진이 중복으로 들어 있어요.");
        }
        return assetIds.stream().map(id -> {
            UploadAsset asset = uploadAssetRepository.find(id)
                .filter(UploadAsset::isUploaded)
                .orElseThrow(() -> new CoreException(ErrorType.UPLOAD_NOT_FOUND,
                    "업로드가 끝나지 않았거나 찾을 수 없는 사진이 있어요: " + id));
            if (!asset.ownedBy(requester)) {
                throw new CoreException(ErrorType.RESULT_ACCESS_DENIED);
            }
            return asset.getKey();
        }).toList();
    }

    public void markUsed(List<String> assetIds) {
        assetIds.forEach(uploadAssetRepository::remove);
    }

    private void discard(UploadAsset asset) {
        uploadAssetRepository.remove(asset.getAssetId());
        try {
            fileStorage.delete(asset.getKey());
        } catch (Exception e) {
            log.warn("검증 실패 파일 삭제 실패 key={}", asset.getKey(), e);
        }
    }

    /** 소재 등록에 쓰이지 않은 임시 사진 정리 (게스트 만료 7일 기준) */
    @Scheduled(fixedDelay = 3_600_000)
    void cleanupUnused() {
        for (UploadAsset asset : uploadAssetRepository.removeCreatedBefore(Instant.now().minus(ASSET_TTL))) {
            try {
                fileStorage.delete(asset.getKey());
            } catch (Exception e) {
                log.warn("임시 사진 정리 실패 key={}", asset.getKey(), e);
            }
        }
    }
}
