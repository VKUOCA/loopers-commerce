package com.loopers.interfaces.api.upload;

import com.loopers.application.upload.UploadInfo;
import com.loopers.interfaces.api.ApiResponse;
import com.loopers.support.auth.Requester;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "02 · 소재 등록 / 사진")
public interface UploadV1ApiSpec {

    @Operation(summary = "이미지 업로드 준비 (202)", description = "JPG·PNG, 장당 10MiB. presigned PUT URL(300초) 발급")
    ApiResponse<UploadInfo.Prepared> prepare(UploadV1Dto.PrepareRequest request, @Parameter(hidden = true) Requester requester);

    @Operation(summary = "이미지 업로드 완료 확인 (203)", description = "실제 파일 크기·형식 확인")
    ApiResponse<UploadInfo.Completed> complete(String assetId, @Parameter(hidden = true) Requester requester);
}
