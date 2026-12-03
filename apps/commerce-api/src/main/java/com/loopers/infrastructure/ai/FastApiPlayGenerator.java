package com.loopers.infrastructure.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.loopers.domain.ai.PlayGenerator;
import com.loopers.domain.ai.SceneDraft;
import com.loopers.domain.exploration.SceneType;
import com.loopers.support.config.ZaoneProperties;
import com.loopers.support.error.CoreException;
import com.loopers.support.error.ErrorType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.net.SocketTimeoutException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * FastAPI 내부 호출 (X-Internal-Token). AI 서버 주소는 외부에 열지 않는다.
 */
@Slf4j
@Component
public class FastApiPlayGenerator implements PlayGenerator {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public FastApiPlayGenerator(ZaoneProperties properties, ObjectMapper objectMapper) {
        ZaoneProperties.Ai ai = properties.ai();
        this.objectMapper = objectMapper;
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(ai.connectTimeoutSeconds()));
        factory.setReadTimeout(Duration.ofSeconds(ai.readTimeoutSeconds()));
        this.restClient = RestClient.builder()
            .baseUrl(ai.baseUrl())
            .requestFactory(factory)
            .defaultHeader("X-Internal-Token", ai.internalToken())
            .build();
    }

    @Override
    public List<SceneDraft> generate(Long materialId, Map<String, Object> material, List<String> imageRefs,
                                     List<SceneType> sceneTypes, String additionalPrompt) {
        FastApiDto.GenerateRequest request = new FastApiDto.GenerateRequest(requestId(), materialId, material, imageRefs,
            sceneTypes.stream().map(Enum::name).toList(), additionalPrompt);
        FastApiDto.GenerateResult result = post("/api/v1/internal/ai/generate", request,
            new ParameterizedTypeReference<FastApiDto.Envelope<FastApiDto.GenerateResult>>() {
            });

        // 장면 유형별로 하나씩. 빠진 장면·모르는 유형은 SCENE_INVALID_RESPONSE
        Map<SceneType, SceneDraft> byType = new EnumMap<>(SceneType.class);
        if (result.scenes() != null) {
            for (FastApiDto.SceneResult scene : result.scenes()) {
                SceneType type = parseType(scene.sceneType());
                if (type != null) {
                    byType.putIfAbsent(type, toDraft(type, scene));
                }
            }
        }
        List<SceneDraft> drafts = new ArrayList<>();
        for (SceneType type : sceneTypes) {
            drafts.add(byType.getOrDefault(type, SceneDraft.invalid(type)));
        }
        return drafts;
    }

    @Override
    public SceneDraft generateScene(SceneType sceneType, Map<String, Object> material, List<String> imageRefs,
                                    String additionalPrompt, List<OtherScene> otherScenes) {
        FastApiDto.GenerateSceneRequest request = new FastApiDto.GenerateSceneRequest(requestId(), sceneType.name(),
            material, imageRefs, additionalPrompt,
            otherScenes.stream().map(o -> new FastApiDto.OtherScene(o.sceneType().name(), o.title())).toList());
        FastApiDto.SceneResult scene = post("/api/v1/internal/ai/generate-scene", request,
            new ParameterizedTypeReference<FastApiDto.Envelope<FastApiDto.SceneResult>>() {
            });
        if (scene.sceneType() != null && parseType(scene.sceneType()) != sceneType) {
            return SceneDraft.invalid(sceneType);
        }
        return toDraft(sceneType, scene);
    }

    private SceneDraft toDraft(SceneType type, FastApiDto.SceneResult s) {
        boolean success = "SUCCESS".equalsIgnoreCase(s.status());
        String errorCode = success ? null : (s.error() != null && s.error().code() != null ? s.error().code() : "SCENE_GENERATION_FAILED");
        String errorMessage = success ? null : ErrorType.fromCode(errorCode).getMessage();
        return new SceneDraft(type, success, s.title(), s.usageTransition(), s.description(), s.imageCaption(),
            nn(s.appliedFeatures()), nn(s.combinedMaterials()), nn(s.playExtensions()), nn(s.preUseChecks()),
            s.imageBase64(), s.mimeType(), s.qualityStatus(), s.qualityReason(), s.attemptCount(), errorCode, errorMessage);
    }

    private <T> T post(String path, Object body, ParameterizedTypeReference<FastApiDto.Envelope<T>> type) {
        try {
            FastApiDto.Envelope<T> envelope = restClient.post()
                .uri(path)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(type);
            if (envelope == null || envelope.result() == null) {
                throw new CoreException(ErrorType.AI_GENERATION_FAILED, "AI 서버 응답이 비어 있어요.");
            }
            return envelope.result();
        } catch (RestClientResponseException e) {
            String code = errorCode(e.getResponseBodyAsString());
            log.warn("AI 서버 오류 status={} code={}", e.getStatusCode().value(), code);
            if ("AI_CONTENT_BLOCKED".equals(code)) {
                throw new CoreException(ErrorType.AI_CONTENT_BLOCKED);
            }
            if (e.getStatusCode().value() == 503) {
                throw new CoreException(ErrorType.AI_SERVER_UNAVAILABLE);
            }
            throw new CoreException(ErrorType.AI_GENERATION_FAILED);
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof SocketTimeoutException) {
                throw new CoreException(ErrorType.AI_TIMEOUT);
            }
            log.warn("AI 서버 연결 실패: {}", e.getMessage());
            throw new CoreException(ErrorType.AI_SERVER_UNAVAILABLE);
        }
    }

    private String errorCode(String body) {
        try {
            JsonNode node = objectMapper.readTree(body);
            return node.path("code").asText(null);
        } catch (Exception e) {
            return null;
        }
    }

    private static SceneType parseType(String value) {
        try {
            return value == null ? null : SceneType.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static List<String> nn(List<String> list) {
        return list == null ? List.of() : list;
    }

    private static String requestId() {
        return "req_" + UUID.randomUUID().toString().replace("-", "").substring(0, 16);
    }
}
