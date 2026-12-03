package com.loopers.interfaces.api;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class PublicApiE2ETest {

    @Autowired
    private TestRestTemplate testRestTemplate;

    @DisplayName("GET /api/v1/samples — 샘플 4종을 공통 응답 봉투로 돌려준다.")
    @Test
    void samples() {
        ResponseEntity<JsonNode> res = testRestTemplate.getForEntity("/api/v1/samples", JsonNode.class);
        assertAll(
            () -> assertThat(res.getStatusCode()).isEqualTo(HttpStatus.OK),
            () -> assertThat(res.getBody().get("isSuccess").asBoolean()).isTrue(),
            () -> assertThat(res.getBody().get("code").asText()).isEqualTo("SUCCESS200"),
            () -> assertThat(res.getBody().at("/result/samples")).hasSize(4)
        );
    }

    @DisplayName("없는 샘플은 404 SAMPLE_NOT_FOUND")
    @Test
    void sampleNotFound() {
        ResponseEntity<JsonNode> res = testRestTemplate.getForEntity("/api/v1/samples/nope", JsonNode.class);
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(res.getBody().get("code").asText()).isEqualTo("SAMPLE_NOT_FOUND");
    }

    @DisplayName("POST /api/v1/guest-sessions — 201 과 guest_session 쿠키를 발급한다.")
    @Test
    void guestSession() {
        ResponseEntity<JsonNode> res = testRestTemplate.exchange("/api/v1/guest-sessions", HttpMethod.POST,
            new HttpEntity<>(new HttpHeaders()), JsonNode.class);
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(res.getHeaders().getFirst(HttpHeaders.SET_COOKIE)).startsWith("guest_session=").contains("HttpOnly");
        assertThat(res.getBody().at("/result/expiresAt").asText()).isNotBlank();
    }

    @DisplayName("세션 없이 소재 등록하면 401 AUTH_REQUIRED")
    @Test
    void materialRequiresSession() {
        String body = "{\"imageAssetIds\":[\"ast_1\"],\"description\":\"종이관\"}";
        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.CONTENT_TYPE, "application/json");
        ResponseEntity<JsonNode> res = testRestTemplate.exchange("/api/v1/materials", HttpMethod.POST,
            new HttpEntity<>(body, headers), JsonNode.class);
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(res.getBody().get("code").asText()).isEqualTo("AUTH_REQUIRED");
    }
}
