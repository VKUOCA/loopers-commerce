package com.loopers.interfaces.api.auth;

import com.loopers.interfaces.api.ApiResponse;
import com.loopers.support.auth.Requester;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;

@Tag(name = "05 · 계정 / 결과 저장")
public interface AuthV1ApiSpec {

    @Operation(summary = "회사 이메일 회원가입 (501)",
        description = "가입 즉시 로그인 세션(auth_session) 발급 + 게스트가 만든 소재·탐색을 계정으로 이전 (자동 저장은 아님)")
    ResponseEntity<ApiResponse<AuthV1Dto.SignupResponse>> signup(AuthV1Dto.SignupRequest request,
                                                                 @Parameter(hidden = true) HttpServletRequest httpRequest,
                                                                 @Parameter(hidden = true) Requester requester);

    @Operation(summary = "회사 이메일 로그인 (502)", description = "게스트 데이터 이전 성공 시 guest_session 쿠키 만료")
    ResponseEntity<ApiResponse<AuthV1Dto.LoginResponse>> login(AuthV1Dto.LoginRequest request,
                                                               @Parameter(hidden = true) HttpServletRequest httpRequest,
                                                               @Parameter(hidden = true) Requester requester);

    @Operation(summary = "현재 로그인 정보 조회 (504)")
    ApiResponse<AuthV1Dto.MeResponse> me(@Parameter(hidden = true) Requester requester);

    @Operation(summary = "기업 로그아웃 (505)")
    ApiResponse<Object> logout(@Parameter(hidden = true) HttpServletRequest httpRequest,
                               @Parameter(hidden = true) Requester requester);
}
