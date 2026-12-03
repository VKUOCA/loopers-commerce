package com.loopers.interfaces.api.guest;

import com.loopers.interfaces.api.ApiResponse;
import com.loopers.support.auth.GuestTokenService;
import com.loopers.support.error.ErrorType;
import com.loopers.support.guard.RateLimiter;
import com.loopers.support.time.Times;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.Optional;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/guest-sessions")
public class GuestSessionV1Controller implements GuestSessionV1ApiSpec {

    private final GuestTokenService guestTokenService;
    private final RateLimiter rateLimiter;

    @PostMapping
    @Override
    public ResponseEntity<ApiResponse<GuestSessionV1Dto.GuestSessionResponse>> issue(HttpServletRequest request) {
        Optional<GuestTokenService.GuestToken> existing = guestTokenService.fromRequest(request);
        if (existing.isPresent()) {
            return ResponseEntity.ok(ApiResponse.success("게스트 토큰 재사용",
                new GuestSessionV1Dto.GuestSessionResponse(Times.iso(existing.get().expiresAt()))));
        }
        rateLimiter.acquireOrThrow("guest:" + request.getRemoteAddr(), 30, Duration.ofHours(1), ErrorType.GUEST_RATE_LIMITED);
        GuestTokenService.GuestToken token = guestTokenService.issue();
        return ResponseEntity.status(HttpStatus.CREATED)
            .header(HttpHeaders.SET_COOKIE, guestTokenService.cookie(token).toString())
            .body(ApiResponse.created("게스트 토큰 발급 성공",
                new GuestSessionV1Dto.GuestSessionResponse(Times.iso(token.expiresAt()))));
    }
}
