package com.loopers.infrastructure.ai;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.loopers.domain.exploration.UsageTransition;

import java.util.List;
import java.util.Map;

/** Spring Boot ↔ FastAPI 내부 계약 (명세 702 / 703). 필드명 변경 시 AI 서버와 함께 바꿔야 한다 */
public class FastApiDto {

    public record GenerateRequest(String requestId, Long materialId, Map<String, Object> material,
                                  List<String> imageRefs, List<String> sceneTypes, String additionalPrompt) {
    }

    public record OtherScene(String sceneType, String title) {
    }

    public record GenerateSceneRequest(String requestId, String sceneType, Map<String, Object> material,
                                       List<String> imageRefs, String additionalPrompt, List<OtherScene> otherScenes) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record SceneError(String code, String message) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record SceneResult(String sceneType, String status, String title, UsageTransition usageTransition,
                              String description, String imageCaption, List<String> appliedFeatures,
                              List<String> combinedMaterials, List<String> playExtensions, List<String> preUseChecks,
                              String imageBase64, String mimeType, String qualityStatus, String qualityReason,
                              Integer attemptCount, SceneError error) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record GenerateResult(String requestId, List<SceneResult> scenes) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Envelope<T>(Boolean isSuccess, String code, String message, T result) {
    }
}
