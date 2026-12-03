package com.loopers.domain.exploration;

import com.loopers.support.error.CoreException;
import com.loopers.support.error.ErrorType;

/** 탐색 / 변형 / 조합 */
public enum SceneType {
    EXPLORE, TRANSFORM, COMBINE;

    public static SceneType parse(String value) {
        if (value == null) {
            throw new CoreException(ErrorType.BAD_REQUEST, "sceneType을 입력해 주세요.");
        }
        try {
            return SceneType.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new CoreException(ErrorType.BAD_REQUEST, "sceneType은 EXPLORE, TRANSFORM, COMBINE 중 하나여야 해요.");
        }
    }
}
