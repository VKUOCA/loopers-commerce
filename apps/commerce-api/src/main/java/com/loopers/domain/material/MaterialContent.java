package com.loopers.domain.material;

import java.util.List;

/**
 * 기업이 직접 입력하는 소재 정보 (사진 제외). 필수: description 만.
 */
public record MaterialContent(
    String description,
    String name,
    String previousUse,
    List<String> materialTypes,
    String materialTypeOther,
    List<String> shapes,
    String shapeOther,
    String sizeThickness,
    String color,
    List<String> features,
    String featureOther,
    String intendedActivity,
    String constraints
) {
}
