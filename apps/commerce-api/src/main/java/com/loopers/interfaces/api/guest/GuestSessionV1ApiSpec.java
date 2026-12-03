package com.loopers.interfaces.api.guest;

import com.loopers.interfaces.api.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;

@Tag(name = "02 · 소재 등록 / 사진")
public interface GuestSessionV1ApiSpec {

    @Operation(summary = "게스트 세션 발급 (201)",
        description = "guest_session HttpOnly 쿠키 발급(7일). 유효한 쿠키가 이미 있으면 새로 발급하지 않고 200")
    ResponseEntity<ApiResponse<GuestSessionV1Dto.GuestSessionResponse>> issue(HttpServletRequest request);
}
