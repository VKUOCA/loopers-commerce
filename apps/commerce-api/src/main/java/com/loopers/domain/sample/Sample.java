package com.loopers.domain.sample;

import com.loopers.domain.exploration.UsageTransition;

import java.util.List;

/**
 * 공개 샘플 4종 (사전 생성 데이터, AI 호출 없음).
 * 해외 실제 사례·기관명·원문 링크는 넣지 않는다 (명세 102).
 * image / thumbnail 은 샘플 이미지 기본 URL 뒤에 붙는 상대 경로.
 */
public record Sample(String sampleId, String name, String category, String thumbnail,
                     Material material, List<Scene> scenes) {

    public record Material(String name, List<String> materialTypes, List<String> shapes, List<String> features) {
    }

    public record Scene(String sceneType, String title, String description, UsageTransition usageTransition,
                        List<String> appliedFeatures, List<String> combinedMaterials, List<String> playExtensions,
                        List<String> preUseChecks, String image, String imageCaption) {
    }
}
