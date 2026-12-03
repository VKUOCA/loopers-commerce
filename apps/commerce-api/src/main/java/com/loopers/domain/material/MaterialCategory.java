package com.loopers.domain.material;

import java.util.List;

/**
 * 소재 분류 고정 선택지 (명세 204, 11/29 기획 확정). 값은 표시 문자열 그대로 주고받는다.
 */
public final class MaterialCategory {

    public static final String OTHER = "기타";
    public static final String UNKNOWN = "모름";

    public static final List<String> MATERIAL_TYPES = List.of(
        "종이·판지", "플라스틱", "섬유·원단", "목재", "금속", "고무", "유리", "스펀지·폼", "복합소재", OTHER, UNKNOWN);

    public static final List<String> SHAPES = List.of(
        "판·판재형", "시트·원단형", "원통·관형", "블록형", "조각형", "실·끈형", "비정형", OTHER, UNKNOWN);

    public static final List<String> FEATURES = List.of(
        "잘 휘어짐", "잘 늘어남", "단단함", "부드러움", "가벼움", "속이 비어 있음",
        "서로 끼울 수 있음", "쌓을 수 있음", "빛이 통과함", "표면에 요철이 있음", OTHER, UNKNOWN);

    private MaterialCategory() {
    }
}
