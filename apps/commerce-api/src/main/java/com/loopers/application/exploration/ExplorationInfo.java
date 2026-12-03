package com.loopers.application.exploration;

import com.loopers.domain.exploration.UsageTransition;

import java.util.List;

public class ExplorationInfo {

    public record SceneError(String code, String message, boolean retryable) {
    }

    public record Scene(
        Long sceneId,
        Long generationId,
        String sceneType,
        String status,
        String title,
        String description,
        UsageTransition usageTransition,
        String imageCaption,
        List<String> appliedFeatures,
        List<String> combinedMaterials,
        List<String> playExtensions,
        List<String> preUseChecks,
        String imageUrl,
        String qualityStatus,
        Integer attemptCount,
        SceneError error
    ) {
    }

    public record Detail(Long explorationId, Long materialId, String status, boolean saved, List<Scene> scenes) {
    }

    public record Regenerated(Long explorationId, Scene scene) {
    }

    public record Saved(Long explorationId, Long materialId, Long companyId, boolean saved, String savedAt) {
    }
}
