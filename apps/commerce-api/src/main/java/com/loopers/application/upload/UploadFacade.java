package com.loopers.application.upload;

import com.loopers.domain.upload.UploadAsset;
import com.loopers.domain.upload.UploadService;
import com.loopers.support.auth.Requester;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class UploadFacade {

    private final UploadService uploadService;

    public UploadInfo.Prepared prepare(Requester requester, String contentType, long sizeBytes) {
        UploadService.Prepared prepared = uploadService.prepare(requester, contentType, sizeBytes);
        return new UploadInfo.Prepared(prepared.asset().getAssetId(), prepared.uploadUrl(),
            UploadService.UPLOAD_URL_TTL.getSeconds());
    }

    public UploadInfo.Completed complete(Requester requester, String assetId) {
        UploadAsset asset = uploadService.complete(requester, assetId);
        return new UploadInfo.Completed(asset.getAssetId(), asset.getStatus().name(), asset.getContentType(), asset.getSizeBytes());
    }
}
