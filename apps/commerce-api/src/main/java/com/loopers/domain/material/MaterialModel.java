package com.loopers.domain.material;

import com.loopers.domain.BaseEntity;
import com.loopers.support.error.CoreException;
import com.loopers.support.error.ErrorType;
import com.loopers.support.jpa.StringListConverter;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.Getter;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * ERD: materials. 소유자는 user_id(로그인) 또는 guest_token(게스트 쿠키 해시) 중 하나.
 * 소재 수정은 과거 탐색에도 반영된다 (스냅샷 없음, MVP 허용).
 */
@Getter
@Entity
@Table(name = "materials", indexes = {
    @Index(name = "idx_materials_user", columnList = "user_id"),
    @Index(name = "idx_materials_guest", columnList = "guest_token")
})
public class MaterialModel extends BaseEntity {

    public static final int MAX_IMAGES = 5;

    @Column(nullable = false, length = 300)
    private String description;

    @Column(length = 100)
    private String name;

    @Column(name = "previous_use", length = 300)
    private String previousUse;

    @Convert(converter = StringListConverter.class)
    @Column(name = "material_types", columnDefinition = "TEXT")
    private List<String> materialTypes = new ArrayList<>();

    @Column(name = "material_type_other", length = 300)
    private String materialTypeOther;

    @Convert(converter = StringListConverter.class)
    @Column(columnDefinition = "TEXT")
    private List<String> shapes = new ArrayList<>();

    @Column(name = "shape_other", length = 300)
    private String shapeOther;

    @Column(name = "size_thickness", length = 300)
    private String sizeThickness;

    @Column(length = 100)
    private String color;

    @Convert(converter = StringListConverter.class)
    @Column(columnDefinition = "TEXT")
    private List<String> features = new ArrayList<>();

    @Column(name = "feature_other", length = 300)
    private String featureOther;

    @Column(name = "intended_activity", length = 500)
    private String intendedActivity;

    @Column(length = 1000)
    private String constraints;

    @Column(name = "guest_token", length = 64)
    private String guestToken;

    @Column(name = "user_id")
    private Long userId;

    @OneToMany(mappedBy = "material", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sortOrder ASC")
    private List<MaterialImageModel> images = new ArrayList<>();

    protected MaterialModel() {
    }

    public MaterialModel(Long userId, String guestToken, MaterialContent content, List<String> imageKeys) {
        if (userId == null && guestToken == null) {
            throw new CoreException(ErrorType.AUTH_REQUIRED);
        }
        if (imageKeys == null || imageKeys.isEmpty() || imageKeys.size() > MAX_IMAGES) {
            throw invalid("imageAssetIds", "사진은 1~5장까지 올릴 수 있어요.");
        }
        this.userId = userId;
        this.guestToken = userId != null ? null : guestToken;
        apply(content);
        for (int i = 0; i < imageKeys.size(); i++) {
            images.add(new MaterialImageModel(this, imageKeys.get(i), i));
        }
    }

    /** 소재 정보 전체 교체 (PATCH 는 Facade 에서 기존 값과 합친 뒤 호출) */
    public void update(MaterialContent content) {
        apply(content);
    }

    public void attachToUser(Long userId) {
        this.userId = userId;
        this.guestToken = null;
    }

    public MaterialContent content() {
        return new MaterialContent(description, name, previousUse, materialTypes, materialTypeOther, shapes, shapeOther,
            sizeThickness, color, features, featureOther, intendedActivity, constraints);
    }

    private void apply(MaterialContent c) {
        String desc = trimToNull(c.description());
        if (desc == null) {
            throw invalid("description", "소재 설명을 입력해 주세요.");
        }
        this.description = checkLength("description", desc, 300);
        this.name = checkLength("name", trimToNull(c.name()), 100);
        this.previousUse = checkLength("previousUse", trimToNull(c.previousUse()), 300);
        this.materialTypes = options("materialTypes", c.materialTypes(), MaterialCategory.MATERIAL_TYPES);
        this.materialTypeOther = checkLength("materialTypeOther", trimToNull(c.materialTypeOther()), 300);
        this.shapes = options("shapes", c.shapes(), MaterialCategory.SHAPES);
        this.shapeOther = checkLength("shapeOther", trimToNull(c.shapeOther()), 300);
        this.sizeThickness = checkLength("sizeThickness", trimToNull(c.sizeThickness()), 300);
        this.color = checkLength("color", trimToNull(c.color()), 100);
        this.features = options("features", c.features(), MaterialCategory.FEATURES);
        this.featureOther = checkLength("featureOther", trimToNull(c.featureOther()), 300);
        this.intendedActivity = checkLength("intendedActivity", trimToNull(c.intendedActivity()), 500);
        this.constraints = checkLength("constraints", trimToNull(c.constraints()), 1000);
    }

    /** 허용된 선택지인지, '모름'은 단독 선택인지 확인 */
    private static List<String> options(String field, List<String> values, List<String> allowed) {
        if (values == null) {
            return new ArrayList<>();
        }
        List<String> cleaned = new ArrayList<>(new LinkedHashSet<>(values.stream()
            .filter(Objects::nonNull).map(String::trim).filter(s -> !s.isEmpty()).toList()));
        for (String v : cleaned) {
            if (!allowed.contains(v)) {
                throw invalid(field, "선택할 수 없는 값이에요: " + v);
            }
        }
        if (cleaned.contains(MaterialCategory.UNKNOWN) && cleaned.size() > 1) {
            throw invalid(field, "'모름'은 다른 항목과 함께 선택할 수 없어요.");
        }
        return cleaned;
    }

    private static String trimToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    private static String checkLength(String field, String value, int max) {
        if (value != null && value.length() > max) {
            throw invalid(field, max + "자 이하로 입력해 주세요.");
        }
        return value;
    }

    private static CoreException invalid(String field, String message) {
        return new CoreException(ErrorType.INVALID_MATERIAL_INPUT, null, Map.of("fieldErrors", Map.of(field, message)));
    }
}
