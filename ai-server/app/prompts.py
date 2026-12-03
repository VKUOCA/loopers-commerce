"""장면 유형별 생성 지침. 프롬프트 다듬기는 AI 파트가 이 파일만 고치면 된다."""
from .schemas import Material, SceneType

SCENE_GUIDE: dict[SceneType, str] = {
    SceneType.EXPLORE: (
        "탐색 장면: 소재를 자르거나 고치지 않고 있는 그대로 보고, 만지고, 듣고, 움직여 보며 "
        "소재의 감각과 물성을 알아가는 놀이."
    ),
    SceneType.TRANSFORM: (
        "변형 장면: 소재의 모양, 배치, 쓰임을 바꿔 원래 용도와 다른 놀이 도구로 쓰는 놀이. "
        "기존 쓰임에서 새 쓰임으로 바뀌는 지점이 분명해야 함."
    ),
    SceneType.COMBINE: (
        "조합 장면: 이 소재를 다른 재료와 함께 쓰거나 여러 개를 이어 친구들과 함께 무언가를 만드는 놀이."
    ),
}

SYSTEM_PROMPT = """너는 유아·초등 교육 현장의 '열린 놀이'를 제안하는 도우미다.
기업이 남은 소재를 등록하면, 그 소재로 할 수 있는 가상의 놀이 장면을 제안한다.

반드시 지킬 것:
- 정답이 정해진 활동이 아니라 아이들이 스스로 방법을 찾는 열린 놀이로 제안한다.
- 사용자가 입력하지 않았거나 '모름'으로 둔 특성은 추측해서 단정하지 않는다. 사진에서 확실히 보이는 것만 쓴다.
- 제안은 가상 아이디어다. 안전 인증, 교육 효과 보장, 실제 공급 승인처럼 읽히는 표현을 쓰지 않는다.
- preUseChecks에는 실제로 쓰기 전에 확인할 점(절단면, 위생, 삼킴 위험, 연령 등)을 짧게 적는다.
- 문장은 짧고 쉬운 한국어로, 교사가 바로 읽을 수 있게 쓴다. 과장된 수식어는 쓰지 않는다.
- 같은 탐색의 다른 장면과 겹치지 않는 놀이를 제안한다.

출력은 JSON 하나만:
{
  "title": "놀이 제목 (20자 이내)",
  "description": "장면 설명 2~3문장",
  "usageTransition": {"from": "기존 쓰임", "to": "놀이에서의 새 쓰임"},
  "imageCaption": "이미지 아래 설명 한 줄",
  "appliedFeatures": ["놀이에 활용한 소재 특성"],
  "combinedMaterials": ["함께 쓴 재료, 없으면 빈 배열"],
  "playExtensions": ["이어서 해 볼 확장 놀이"],
  "preUseChecks": ["활용 전 확인 사항"],
  "imagePrompt": "이미지 생성용 영어 프롬프트"
}"""


def material_text(m: Material) -> str:
    def join(values: list[str], other: str | None) -> str | None:
        vals = [v for v in values if v not in ("기타", "모름")]
        if other:
            vals.append(other)
        return ", ".join(vals) if vals else None

    lines = [f"- 소재 설명: {m.description}"]
    pairs = [
        ("소재명", m.name),
        ("기존 쓰임", m.previousUse),
        ("재질", join(m.materialTypes, m.materialTypeOther)),
        ("형태", join(m.shapes, m.shapeOther)),
        ("크기·두께", m.sizeThickness),
        ("색상", m.color),
        ("물성·특징", join(m.features, m.featureOther)),
        ("알아보고 싶은 활용", m.intendedActivity),
        ("특이사항·제약", m.constraints),
    ]
    for label, value in pairs:
        if value:
            lines.append(f"- {label}: {value}")
    return "\n".join(lines)


def user_prompt(m: Material, scene_type: SceneType, additional_prompt: str | None, other_titles: list[str]) -> str:
    parts = [
        "[소재 정보 — 기업이 직접 입력]",
        material_text(m),
        "",
        f"[만들 장면] {SCENE_GUIDE[scene_type]}",
    ]
    if additional_prompt:
        parts.append(f"[추가 조건] {additional_prompt}")
    if other_titles:
        parts.append("[겹치면 안 되는 다른 장면] " + " / ".join(other_titles))
    parts.append("첨부한 소재 사진도 참고해서 JSON으로 답해.")
    return "\n".join(parts)


IMAGE_STYLE = (
    "Soft, warm children's picture-book illustration, pastel colors, bright daylight classroom or playroom, "
    "children around 5-8 years old playing together, the material clearly visible and true to the reference "
    "description, no text, no letters, no logos."
)
