package com.loopers.interfaces.api.upload;

import com.loopers.application.upload.UploadFacade;
import com.loopers.application.upload.UploadInfo;
import com.loopers.interfaces.api.ApiResponse;
import com.loopers.support.auth.Requester;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/uploads")
public class UploadV1Controller implements UploadV1ApiSpec {

    private final UploadFacade uploadFacade;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Override
    public ApiResponse<UploadInfo.Prepared> prepare(@Valid @RequestBody UploadV1Dto.PrepareRequest request, Requester requester) {
        return ApiResponse.created("이미지 업로드 준비 성공",
            uploadFacade.prepare(requester, request.contentType(), request.sizeBytes()));
    }

    @PostMapping("/{assetId}/complete")
    @Override
    public ApiResponse<UploadInfo.Completed> complete(@PathVariable("assetId") String assetId, Requester requester) {
        return ApiResponse.success("이미지 업로드 완료 확인 성공", uploadFacade.complete(requester, assetId));
    }
}
