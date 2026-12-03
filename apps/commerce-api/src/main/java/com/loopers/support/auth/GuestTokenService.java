package com.loopers.support.auth;

import com.loopers.support.config.ZaoneProperties;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;

/**
 * guest_session 쿠키 발급·검증 (별도 게스트 세션 테이블 없음 — 11/30 팀 결정).
 * 쿠키 값 = {32바이트 난수}.{발급 epoch초}.{HMAC 서명} → DB 없이 만료·위조를 검증한다.
 * DB(materials.guest_token, materials_exploration.guest_token)에는 쿠키 값의 SHA-256 해시만 저장.
 */
@Component
@RequiredArgsConstructor
public class GuestTokenService {

    public static final String COOKIE_NAME = "guest_session";

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Base64.Encoder B64 = Base64.getUrlEncoder().withoutPadding();

    private final ZaoneProperties properties;

    public record GuestToken(String rawValue, String hash, Instant issuedAt, Instant expiresAt) {
    }

    public Duration ttl() {
        return Duration.ofDays(properties.guest().ttlDays());
    }

    public GuestToken issue() {
        byte[] random = new byte[32];
        RANDOM.nextBytes(random);
        Instant now = Instant.now();
        String payload = B64.encodeToString(random) + "." + now.getEpochSecond();
        String raw = payload + "." + sign(payload);
        return new GuestToken(raw, sha256(raw), now, now.plus(ttl()));
    }

    public Optional<GuestToken> parse(String raw) {
        if (raw == null || raw.isBlank()) {
            return Optional.empty();
        }
        String[] parts = raw.split("\\.");
        if (parts.length != 3) {
            return Optional.empty();
        }
        String payload = parts[0] + "." + parts[1];
        byte[] expected = sign(payload).getBytes(StandardCharsets.UTF_8);
        if (!MessageDigest.isEqual(expected, parts[2].getBytes(StandardCharsets.UTF_8))) {
            return Optional.empty();
        }
        try {
            Instant issuedAt = Instant.ofEpochSecond(Long.parseLong(parts[1]));
            Instant expiresAt = issuedAt.plus(ttl());
            if (Instant.now().isAfter(expiresAt)) {
                return Optional.empty();
            }
            return Optional.of(new GuestToken(raw, sha256(raw), issuedAt, expiresAt));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    public Optional<GuestToken> fromRequest(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return Optional.empty();
        }
        for (Cookie cookie : cookies) {
            if (COOKIE_NAME.equals(cookie.getName())) {
                return parse(cookie.getValue());
            }
        }
        return Optional.empty();
    }

    public ResponseCookie cookie(GuestToken token) {
        long maxAge = Math.max(0, Duration.between(Instant.now(), token.expiresAt()).getSeconds());
        return baseCookie(token.rawValue()).maxAge(maxAge).build();
    }

    public ResponseCookie expiredCookie() {
        return baseCookie("").maxAge(0).build();
    }

    private ResponseCookie.ResponseCookieBuilder baseCookie(String value) {
        return ResponseCookie.from(COOKIE_NAME, value)
            .httpOnly(true)
            .secure(properties.cookieSecure())
            .sameSite("Lax")
            .path("/");
    }

    private String sign(String payload) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(properties.guest().secret().getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return B64.encodeToString(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    public static String sha256(String value) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
