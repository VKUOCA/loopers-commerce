package com.loopers.application.material;

import java.util.List;

public class MaterialInfo {

    public record Created(Long materialId, int imageCount) {
    }

    public record Image(Long imageId, String imageUrl, int sortOrder) {
    }

    public record Detail(
        Long materialId,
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
        String constraints,
        List<Image> images,
        String createdAt
    ) {
    }

    public record Categories(List<String> materialTypes, List<String> shapes, List<String> features) {
    }
}
