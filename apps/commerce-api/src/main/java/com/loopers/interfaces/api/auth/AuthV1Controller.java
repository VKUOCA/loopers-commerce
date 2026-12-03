package com.loopers.interfaces.api.auth;

import com.loopers.application.auth.AuthFacade;
import com.loopers.application.auth.AuthInfo;
import com.loopers.interfaces.api.ApiResponse;
import com.loopers.support.auth.GuestTokenService;
import com.loopers.support.auth.Requester;
import com.loopers.support.auth.RequesterArgumentResolver;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/auth")
public class AuthV1Controller implements AuthV1ApiSpec {

    private final AuthFacade authFacade;
    private final GuestTokenService guestTokenService;

    @PostMapping("/signup")
    @Override
    public ResponseEntity<ApiResponse<AuthV1Dto.SignupResponse>> signup(@Valid @RequestBody AuthV1Dto.SignupRequest request,
                                                                        HttpServletRequest httpRequest, Requester requester) {
        AuthInfo info = authFacade.signup(request.email(), request.companyName(), request.password(),
            request.passwordConfirm(), requester.clientIp());
        ResponseEntity.BodyBuilder builder = ResponseEntity.status(HttpStatus.CREATED);
        startSession(httpRequest, info.companyId(), requester, builder);
        return builder.body(ApiResponse.created("기업 계정이 생성되었습니다.", AuthV1Dto.SignupResponse.from(info)));
    }

    @PostMapping("/login")
    @Override
    public ResponseEntity<ApiResponse<AuthV1Dto.LoginResponse>> login(@Valid @RequestBody AuthV1Dto.LoginRequest request,
                                                                      HttpServletRequest httpRequest, Requester requester) {
        AuthInfo info = authFacade.login(request.email(), request.password(), requester.clientIp());
        ResponseEntity.BodyBuilder builder = ResponseEntity.ok();
        startSession(httpRequest, info.companyId(), requester, builder);
        return builder.body(ApiResponse.success("로그인했습니다.", AuthV1Dto.LoginResponse.from(info)));
    }

    @GetMapping("/me")
    @Override
    public ApiResponse<AuthV1Dto.MeResponse> me(Requester requester) {
        return ApiResponse.success("현재 로그인 정보 조회 성공", AuthV1Dto.MeResponse.from(authFacade.me(requester.requireUserId())));
    }

    @PostMapping("/logout")
    @Override
    public ApiResponse<Object> logout(HttpServletRequest httpRequest, Requester requester) {
        requester.requireUserId();
        HttpSession session = httpRequest.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return ApiResponse.success("로그아웃했습니다.", null);
    }

    /**
     * 세션 고정 방지(기존 세션 폐기 후 새로 발급) + 게스트 데이터 이전.
     * 이전에 성공했을 때만 guest_session 쿠키를 만료하고, 실패하면 남겨서 다음 로그인 때 다시 시도한다.
     */
    private void startSession(HttpServletRequest httpRequest, Long userId, Requester requester,
                              ResponseEntity.BodyBuilder builder) {
        HttpSession old = httpRequest.getSession(false);
        if (old != null) {
            old.invalidate();
        }
        httpRequest.getSession(true).setAttribute(RequesterArgumentResolver.SESSION_USER_ID, userId);

        if (requester.hasGuest()) {
            try {
                authFacade.transferGuestData(requester.guestHash(), userId);
                builder.header(HttpHeaders.SET_COOKIE, guestTokenService.expiredCookie().toString());
            } catch (Exception e) {
                log.warn("게스트 데이터 이전 실패 userId={}", userId, e);
            }
        }
    }
}
