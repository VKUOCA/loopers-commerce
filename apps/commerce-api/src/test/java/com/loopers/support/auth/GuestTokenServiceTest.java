package com.loopers.support.auth;

import com.loopers.support.config.ZaoneProperties;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class GuestTokenServiceTest {

    private final GuestTokenService service = new GuestTokenService(new ZaoneProperties(
        "http://localhost:3000", "http://localhost:8080", false,
        new ZaoneProperties.Guest("test-secret-test-secret-test-secret", 7),
        null, null, null));

    @DisplayName("발급한 토큰은 다시 검증되고, 해시는 64자 SHA-256 이다.")
    @Test
    void issuedTokenIsValid() {
        GuestTokenService.GuestToken token = service.issue();
        assertThat(service.parse(token.rawValue())).isPresent();
        assertThat(token.hash()).hasSize(64).isEqualTo(GuestTokenService.sha256(token.rawValue()));
    }

    @DisplayName("서명을 바꾼 토큰이나 형식이 틀린 값은 거부한다.")
    @Test
    void rejectsTampered() {
        String raw = service.issue().rawValue();
        String tampered = raw.substring(0, raw.lastIndexOf('.') + 1) + "forged";
        assertThat(service.parse(tampered)).isEmpty();
        assertThat(service.parse("not-a-token")).isEmpty();
        assertThat(service.parse(null)).isEmpty();
    }
}
