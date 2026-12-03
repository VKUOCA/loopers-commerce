package com.loopers.application.material;

import com.fasterxml.jackson.databind.JsonNode;
import com.loopers.domain.material.MaterialCategory;
import com.loopers.domain.material.MaterialContent;
import com.loopers.domain.material.MaterialModel;
import com.loopers.domain.material.MaterialService;
import com.loopers.domain.storage.FileStorage;
import com.loopers.domain.upload.UploadService;
import com.loopers.support.auth.Requester;
import com.loopers.support.error.CoreException;
import com.loopers.support.error.ErrorType;
import com.loopers.support.time.Times;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
@Component
public class MaterialFacade {

    public static final Duration IMAGE_URL_TTL = Duration.ofMinutes(10);

    private final MaterialService materialService;
    private final UploadService uploadService;
    private final FileStorage fileStorage;

    public MaterialInfo.Categories categories() {
        return new MaterialInfo.Categories(MaterialCategory.MATERIAL_TYPES, MaterialCategory.SHAPES, MaterialCategory.FEATURES);
    }

    public MaterialInfo.Created register(Requester requester, List<String> imageAssetIds, MaterialContent content) {
        requester.requireSession();
        List<String> keys = uploadService.resolveKeys(requester, imageAssetIds);
        MaterialModel material = materialService.register(requester, content, keys);
        uploadService.markUsed(imageAssetIds);
        return new MaterialInfo.Created(material.getId(), keys.size());
    }

    public MaterialInfo.Detail get(Requester requester, Long materialId) {
        return toDetail(materialService.getOwned(requester, materialId));
    }

    /** PATCH: 보낸 필드만 반영 (명시적 null = 값 지우기). 사진 교체는 MVP 명세에 없음 */
    public MaterialInfo.Detail patch(Requester requester, Long materialId, JsonNode body) {
        if (body == null || !body.isObject()) {
            throw new CoreException(ErrorType.INVALID_MATERIAL_INPUT);
        }
        MaterialContent cur = materialService.getOwned(requester, materialId).content();
        MaterialContent merged = new MaterialContent(
            text(body, "description", cur.description()),
            text(body, "name", cur.name()),
            text(body, "previousUse", cur.previousUse()),
            list(body, "materialTypes", cur.materialTypes()),
            text(body, "materialTypeOther", cur.materialTypeOther()),
            list(body, "shapes", cur.shapes()),
            text(body, "shapeOther", cur.shapeOther()),
            text(body, "sizeThickness", cur.sizeThickness()),
            text(body, "color", cur.color()),
            list(body, "features", cur.features()),
            text(body, "featureOther", cur.featureOther()),
            text(body, "intendedActivity", cur.intendedActivity()),
            text(body, "constraints", cur.constraints())
        );
        return toDetail(materialService.update(requester, materialId, merged));
    }

    public MaterialInfo.Detail toDetail(MaterialModel m) {
        List<MaterialInfo.Image> images = m.getImages().stream()
            .map(i -> new MaterialInfo.Image(i.getId(), fileStorage.presignGet(i.getImageS3(), IMAGE_URL_TTL), i.getSortOrder()))
            .toList();
        return new MaterialInfo.Detail(m.getId(), m.getDescription(), m.getName(), m.getPreviousUse(),
            m.getMaterialTypes(), m.getMaterialTypeOther(), m.getShapes(), m.getShapeOther(),
            m.getSizeThickness(), m.getColor(), m.getFeatures(), m.getFeatureOther(),
            m.getIntendedActivity(), m.getConstraints(), images, Times.iso(m.getCreatedAt()));
    }

    /** AI 서버로 보낼 소재 정보 (기업이 직접 입력한 값만, 추정값 없음) */
    public static Map<String, Object> toAiMaterial(MaterialModel m) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("description", m.getDescription());
        map.put("name", m.getName());
        map.put("previousUse", m.getPreviousUse());
        map.put("materialTypes", m.getMaterialTypes());
        map.put("materialTypeOther", m.getMaterialTypeOther());
        map.put("shapes", m.getShapes());
        map.put("shapeOther", m.getShapeOther());
        map.put("sizeThickness", m.getSizeThickness());
        map.put("color", m.getColor());
        map.put("features", m.getFeatures());
        map.put("featureOther", m.getFeatureOther());
        map.put("intendedActivity", m.getIntendedActivity());
        map.put("constraints", m.getConstraints());
        return map;
    }

    public List<String> imageUrls(MaterialModel m) {
        return m.getImages().stream().map(i -> fileStorage.presignGet(i.getImageS3(), IMAGE_URL_TTL)).toList();
    }

    private static String text(JsonNode body, String field, String current) {
        if (!body.has(field)) {
            return current;
        }
        JsonNode node = body.get(field);
        if (node.isNull()) {
            return null;
        }
        if (!node.isTextual()) {
            throw invalid(field, "문자열이어야 해요.");
        }
        return node.asText();
    }

    private static List<String> list(JsonNode body, String field, List<String> current) {
        if (!body.has(field)) {
            return current;
        }
        JsonNode node = body.get(field);
        if (node.isNull()) {
            return new ArrayList<>();
        }
        if (!node.isArray()) {
            throw invalid(field, "배열이어야 해요.");
        }
        List<String> values = new ArrayList<>();
        for (JsonNode element : node) {
            if (!element.isTextual()) {
                throw invalid(field, "문자열 배열이어야 해요.");
            }
            values.add(element.asText());
        }
        return values;
    }

    private static CoreException invalid(String field, String message) {
        return new CoreException(ErrorType.INVALID_MATERIAL_INPUT, null, Map.of("fieldErrors", Map.of(field, message)));
    }
}
