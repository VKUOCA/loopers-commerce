package com.loopers.application.auth;

import com.loopers.domain.exploration.ExplorationService;
import com.loopers.domain.material.MaterialService;
import com.loopers.domain.user.UserModel;
import com.loopers.domain.user.UserService;
import com.loopers.support.error.ErrorType;
import com.loopers.support.guard.RateLimiter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;

@RequiredArgsConstructor
@Component
public class AuthFacade {

    private final UserService userService;
    private final MaterialService materialService;
    private final ExplorationService explorationService;
    private final RateLimiter rateLimiter;

    public AuthInfo signup(String email, String companyName, String password, String passwordConfirm, String clientIp) {
        rateLimiter.acquireOrThrow("signup:" + clientIp, 10, Duration.ofHours(1), ErrorType.SIGNUP_RATE_LIMITED);
        return AuthInfo.from(userService.signup(email, companyName, password, passwordConfirm));
    }

    public AuthInfo login(String email, String password, String clientIp) {
        String key = "login:" + clientIp + ":" + UserService.normalizeEmail(email);
        rateLimiter.acquireOrThrow(key, 10, Duration.ofMinutes(10), ErrorType.LOGIN_RATE_LIMITED);
        return AuthInfo.from(userService.authenticate(email, password));
    }

    public AuthInfo me(Long userId) {
        UserModel user = userService.get(userId);
        return AuthInfo.from(user);
    }

    /**
     * 게스트가 만든 소재·탐색을 회원 계정으로 이전 (한 트랜잭션).
     * saved_at 은 바꾸지 않는다 → 로그인·가입만으로 내 탐색 기록에 자동 저장되지 않음.
     */
    @Transactional
    public void transferGuestData(String guestHash, Long userId) {
        materialService.transferGuestToUser(guestHash, userId);
        explorationService.transferGuestToUser(guestHash, userId);
    }
}
