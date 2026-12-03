package com.loopers.interfaces.api.material;

import com.fasterxml.jackson.databind.JsonNode;
import com.loopers.application.material.MaterialFacade;
import com.loopers.application.material.MaterialInfo;
import com.loopers.interfaces.api.ApiResponse;
import com.loopers.support.auth.Requester;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
public class MaterialV1Controller implements MaterialV1ApiSpec {

    private final MaterialFacade materialFacade;

    @GetMapping("/api/v1/material-categories")
    @Override
    public ApiResponse<MaterialInfo.Categories> getCategories() {
        return ApiResponse.success("소재 분류 목록 성공", materialFacade.categories());
    }

    @PostMapping("/api/v1/materials")
    @ResponseStatus(HttpStatus.CREATED)
    @Override
    public ApiResponse<MaterialInfo.Created> register(@Valid @RequestBody MaterialV1Dto.RegisterRequest request,
                                                      Requester requester) {
        return ApiResponse.created("내 소재 초안 등록 성공",
            materialFacade.register(requester, request.imageAssetIds(), request.toContent()));
    }

    @GetMapping("/api/v1/materials/{materialId}")
    @Override
    public ApiResponse<MaterialInfo.Detail> getMaterial(@PathVariable("materialId") Long materialId, Requester requester) {
        return ApiResponse.success("소재 상세 조회 성공", materialFacade.get(requester, materialId));
    }

    @PatchMapping("/api/v1/materials/{materialId}")
    @Override
    public ApiResponse<MaterialInfo.Detail> patchMaterial(@PathVariable("materialId") Long materialId,
                                                          @RequestBody JsonNode body, Requester requester) {
        return ApiResponse.success("소재 정보 수정 성공", materialFacade.patch(requester, materialId, body));
    }
}
