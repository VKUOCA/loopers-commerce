package com.loopers.interfaces.api.exploration;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.loopers.application.exploration.ExplorationInfo;
import com.loopers.domain.exploration.UsageTransition;
import jakarta.validation.constraints.Size;

import java.util.List;

public class ExplorationV1Dto {

    /** 401 */
    public record CreateRequest(
        @Size(max = 500, message = "추가 조건은 500자 이하로 입력해 주세요.") String additionalPrompt,
        Boolean externalAiConsent,
        /* MVP 미사용 — 전달돼도 무시 */
        Long basedOnExplorationId
    ) {
    }

    /** 403 — externalAiConsent 는 보내지 않음 (401 동의 그대로 적용) */
    public record RegenerateRequest(
        @Size(max = 500, message = "추가 조건은 500자 이하로 입력해 주세요.") String additionalPrompt
    ) {
    }

    /** 장면 응답은 null 필드도 그대로 내려준다 (명세 예시와 동일) */
    @JsonInclude(JsonInclude.Include.ALWAYS)
    public record SceneResponse(
        Long sceneId, Long generationId, String sceneType, String status, String title, String description,
        UsageTransition usageTransition, String imageCaption, List<String> appliedFeatures,
        List<String> combinedMaterials, List<String> playExtensions, List<String> preUseChecks,
        String imageUrl, String qualityStatus, Integer attemptCount, ExplorationInfo.SceneError error
    ) {
        public static SceneResponse from(ExplorationInfo.Scene s) {
            return new SceneResponse(s.sceneId(), s.generationId(), s.sceneType(), s.status(), s.title(), s.description(),
                s.usageTransition(), s.imageCaption(), s.appliedFeatures(), s.combinedMaterials(), s.playExtensions(),
                s.preUseChecks(), s.imageUrl(), s.qualityStatus(), s.attemptCount(), s.error());
        }
    }

    public record ExplorationResponse(Long explorationId, Long materialId, String status, boolean saved,
                                      List<SceneResponse> scenes) {
        public static ExplorationResponse from(ExplorationInfo.Detail d) {
            return new ExplorationResponse(d.explorationId(), d.materialId(), d.status(), d.saved(),
                d.scenes().stream().map(SceneResponse::from).toList());
        }
    }

    /** 403 응답 — 명세대로 평평한 구조 */
    @JsonInclude(JsonInclude.Include.ALWAYS)
    public record RegenerateResponse(
        Long explorationId, Long sceneId, Long generationId, String sceneType, String status, String title,
        String description, UsageTransition usageTransition, String imageCaption, List<String> appliedFeatures,
        List<String> combinedMaterials, List<String> playExtensions, List<String> preUseChecks,
        String qualityStatus, String imageUrl, ExplorationInfo.SceneError error
    ) {
        public static RegenerateResponse from(ExplorationInfo.Regenerated r) {
            ExplorationInfo.Scene s = r.scene();
            return new RegenerateResponse(r.explorationId(), s.sceneId(), s.generationId(), s.sceneType(), s.status(),
                s.title(), s.description(), s.usageTransition(), s.imageCaption(), s.appliedFeatures(),
                s.combinedMaterials(), s.playExtensions(), s.preUseChecks(), s.qualityStatus(), s.imageUrl(), s.error());
        }
    }
}
