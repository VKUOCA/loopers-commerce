package com.loopers.interfaces.api.material;

import com.fasterxml.jackson.databind.JsonNode;
import com.loopers.application.material.MaterialInfo;
import com.loopers.interfaces.api.ApiResponse;
import com.loopers.support.auth.Requester;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "02 · 소재 등록 / 사진")
public interface MaterialV1ApiSpec {

    @Operation(summary = "소재 분류 목록 (204)")
    ApiResponse<MaterialInfo.Categories> getCategories();

    @Operation(summary = "내 소재 초안 등록 (205)")
    ApiResponse<MaterialInfo.Created> register(MaterialV1Dto.RegisterRequest request, @Parameter(hidden = true) Requester requester);

    @Operation(summary = "소재 상세 조회 (206)")
    ApiResponse<MaterialInfo.Detail> getMaterial(Long materialId, @Parameter(hidden = true) Requester requester);

    @Operation(summary = "소재 정보 수정 (207)", description = "보낸 필드만 수정, null 을 보내면 값을 지움. description 은 비울 수 없음")
    ApiResponse<MaterialInfo.Detail> patchMaterial(Long materialId, JsonNode body, @Parameter(hidden = true) Requester requester);
}
