package com.loopers.interfaces.api.material;

import com.loopers.domain.material.MaterialContent;
import com.loopers.support.error.ErrorType;
import com.loopers.support.error.ValidationErrorType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public class MaterialV1Dto {

    /** 205 — 사진 1~5장 + 소재 설명 필수, 나머지 선택 */
    @ValidationErrorType(ErrorType.INVALID_MATERIAL_INPUT)
    public record RegisterRequest(
        @NotNull(message = "사진을 1장 이상 올려 주세요.")
        @Size(min = 1, max = 5, message = "사진은 1~5장까지 올릴 수 있어요.") List<String> imageAssetIds,
        @NotBlank(message = "소재 설명을 입력해 주세요.")
        @Size(max = 300, message = "소재 설명은 300자 이하로 입력해 주세요.") String description,
        @Size(max = 100, message = "소재명은 100자 이하로 입력해 주세요.") String name,
        @Size(max = 300) String previousUse,
        List<String> materialTypes,
        @Size(max = 300) String materialTypeOther,
        List<String> shapes,
        @Size(max = 300) String shapeOther,
        @Size(max = 300) String sizeThickness,
        @Size(max = 100) String color,
        List<String> features,
        @Size(max = 300) String featureOther,
        @Size(max = 500) String intendedActivity,
        @Size(max = 1000) String constraints
    ) {
        public MaterialContent toContent() {
            return new MaterialContent(description, name, previousUse, materialTypes, materialTypeOther, shapes, shapeOther,
                sizeThickness, color, features, featureOther, intendedActivity, constraints);
        }
    }
}
