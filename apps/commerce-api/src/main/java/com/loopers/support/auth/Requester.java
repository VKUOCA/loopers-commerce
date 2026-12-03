package com.loopers.support.auth;

import com.loopers.support.error.CoreException;
import com.loopers.support.error.ErrorType;

/**
 * 요청자 식별 정보. 소유권은 서버가 검증한 쿠키로만 판단한다 (요청 본문의 ID 는 믿지 않음).
 *
 * @param userId    auth_session(HttpSession)의 로그인 계정 ID. 없으면 null
 * @param guestHash 유효한 guest_session 쿠키 값의 SHA-256 해시. 없으면 null
 * @param clientIp  요청 제한용
 */
public record Requester(Long userId, String guestHash, String clientIp) {

    public boolean isLoggedIn() {
        return userId != null;
    }

    public boolean hasGuest() {
        return guestHash != null;
    }

    /** 게스트 세션 또는 로그인 세션 중 하나는 있어야 하는 API */
    public void requireSession() {
        if (userId == null && guestHash == null) {
            throw new CoreException(ErrorType.AUTH_REQUIRED);
        }
    }

    public Long requireUserId() {
        if (userId == null) {
            throw new CoreException(ErrorType.AUTH_REQUIRED);
        }
        return userId;
    }

    /** 리소스 소유자(user_id / guest_token)가 요청자와 같은지 */
    public boolean owns(Long ownerUserId, String ownerGuestToken) {
        if (ownerUserId != null) {
            return ownerUserId.equals(userId);
        }
        return guestHash != null && guestHash.equals(ownerGuestToken);
    }

    /** 요청 제한·멱등 키용 식별자 */
    public String key() {
        if (userId != null) {
            return "u:" + userId;
        }
        return guestHash != null ? "g:" + guestHash : "ip:" + clientIp;
    }
}
