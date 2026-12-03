package com.loopers.application.sample;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.loopers.domain.exploration.UsageTransition;

import java.util.List;

public class SampleInfo {

    public record Summary(String sampleId, String name, String category, String thumbnailUrl, int sceneCount) {
    }

    public record Material(String name, List<String> materialTypes, List<String> shapes, List<String> features) {
    }

    public record Scene(String sceneType, String title, String description,
                        @JsonProperty("isAiGenerated") boolean isAiGenerated,
                        UsageTransition usageTransition, List<String> appliedFeatures, List<String> combinedMaterials,
                        List<String> playExtensions, List<String> preUseChecks, String imageUrl, String imageCaption) {
    }

    public record Detail(String sampleId, Material material, List<Scene> scenes) {
    }
}
