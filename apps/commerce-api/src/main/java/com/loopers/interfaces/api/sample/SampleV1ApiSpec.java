package com.loopers.interfaces.api.sample;

import com.loopers.application.sample.SampleInfo;
import com.loopers.interfaces.api.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "01 · 메인 / 샘플", description = "사전 생성된 샘플 4종. 로그인 없이 조회")
public interface SampleV1ApiSpec {

    @Operation(summary = "샘플 목록 조회 (101)")
    ApiResponse<SampleV1Dto.SampleListResponse> getSamples();

    @Operation(summary = "샘플 상세 조회 (102)", description = "소재 정보와 AI 가상 놀이 장면 3개. 해외 실제 사례는 포함하지 않음")
    ApiResponse<SampleInfo.Detail> getSample(@Schema(description = "예: paper-tube") String sampleId);
}
