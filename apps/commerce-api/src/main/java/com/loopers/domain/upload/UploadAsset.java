package com.loopers.domain.upload;

import com.loopers.support.auth.Requester;
import lombok.Getter;

import java.time.Instant;

/**
 * 임시 업로드(assetId). 명세상 DB 에 저장하지 않는다 → 메모리 저장소 사용.
 * assetId 는 materials_images.id 와 다른 값이다.
 */
@Getter
public class UploadAsset {

    public enum Status { ISSUED, UPLOADED }

    private final String assetId;
    private final String key;
    private final Long ownerUserId;
    private final String ownerGuestHash;
    private final Instant createdAt = Instant.now();
    private volatile Status status = Status.ISSUED;
    private volatile String contentType;
    private volatile long sizeBytes;

    public UploadAsset(String assetId, String key, Long ownerUserId, String ownerGuestHash, String contentType, long sizeBytes) {
        this.assetId = assetId;
        this.key = key;
        this.ownerUserId = ownerUserId;
        this.ownerGuestHash = ownerGuestHash;
        this.contentType = contentType;
        this.sizeBytes = sizeBytes;
    }

    public boolean ownedBy(Requester requester) {
        return (ownerUserId != null && ownerUserId.equals(requester.userId()))
            || (ownerGuestHash != null && ownerGuestHash.equals(requester.guestHash()));
    }

    public void markUploaded(String actualContentType, long actualSize) {
        this.contentType = actualContentType;
        this.sizeBytes = actualSize;
        this.status = Status.UPLOADED;
    }

    public boolean isUploaded() {
        return status == Status.UPLOADED;
    }
}
