"""외부 API 없이 동작하는 생성기. 로컬 연동·시연(AI 꺼둔 상태 대체)용."""
import base64
import hashlib
import io
import random

from PIL import Image, ImageDraw

from ..schemas import Material, SceneResult, SceneType, UsageTransition
from .base import SceneGenerator

_TEMPLATES = {
    SceneType.EXPLORE: {
        "title": "{name} 만지고 들어 보기",
        "description": "{name}을(를) 손으로 만지고, 흔들고, 귀에 대 보며 어떤 느낌과 소리가 나는지 찾아봐요. "
                       "친구와 발견한 점을 서로 이야기해요.",
        "to": "감각을 탐색하는 재료",
        "caption": "{name}을(를) 살펴보는 아이들",
        "extensions": ["발견한 느낌을 그림으로 남기기"],
        "combined": [],
    },
    SceneType.TRANSFORM: {
        "title": "{name}로 새 도구 만들기",
        "description": "{name}의 모양과 놓는 방법을 바꿔 원래와 다른 놀이 도구로 써 봐요. "
                       "어떻게 바꾸면 더 재미있는지 아이들이 직접 정해요.",
        "to": "새로운 놀이 도구",
        "caption": "{name}을(를) 바꿔서 노는 모습",
        "extensions": ["바꾼 도구에 이름 붙이기"],
        "combined": ["마스킹 테이프"],
    },
    SceneType.COMBINE: {
        "title": "{name} 함께 이어 만들기",
        "description": "{name}을(를) 다른 재료와 이어 붙여 친구들과 큰 작품을 만들어요. "
                       "만들면서 역할을 나누고 계획을 바꿔 가요.",
        "to": "함께 만드는 구성 재료",
        "caption": "{name}을(를) 이어 만든 작품",
        "extensions": ["완성한 작품으로 이야기 놀이하기"],
        "combined": ["골판지", "끈"],
    },
}

_PALETTES = {
    SceneType.EXPLORE: [(255, 236, 210), (255, 196, 140), (240, 150, 110)],
    SceneType.TRANSFORM: [(220, 236, 255), (150, 190, 250), (90, 140, 230)],
    SceneType.COMBINE: [(225, 245, 225), (160, 215, 170), (100, 175, 130)],
}


def _placeholder_png(seed: str, scene_type: SceneType, size: int = 512) -> bytes:
    rnd = random.Random(hashlib.sha256(seed.encode()).hexdigest())
    bg, mid, dark = _PALETTES[scene_type]
    img = Image.new("RGB", (size, size), bg)
    d = ImageDraw.Draw(img)
    for _ in range(9):
        r = rnd.randint(size // 12, size // 5)
        x, y = rnd.randint(0, size), rnd.randint(0, size)
        color = rnd.choice([mid, dark])
        if rnd.random() < 0.5:
            d.ellipse([x - r, y - r, x + r, y + r], fill=color)
        else:
            d.rounded_rectangle([x - r, y - r // 2, x + r, y + r // 2], radius=r // 3, fill=color)
    buf = io.BytesIO()
    img.save(buf, format="PNG")
    return buf.getvalue()


class MockGenerator(SceneGenerator):
    async def generate_scene(self, material: Material, scene_type: SceneType, image_refs: list[str],
                             additional_prompt: str | None, other_titles: list[str]) -> SceneResult:
        t = _TEMPLATES[scene_type]
        name = material.name or "이 소재"
        features = [f for f in material.features if f not in ("기타", "모름")]
        if material.featureOther:
            features.append(material.featureOther)
        description = t["description"].format(name=name)
        if additional_prompt:
            description += f" ({additional_prompt})"
        checks = ["모서리·절단면 상태 확인", "세척·위생 상태 확인"]
        if material.constraints:
            checks.append(material.constraints)

        png = _placeholder_png(f"{material.description}|{scene_type.value}|{additional_prompt}", scene_type)
        return SceneResult(
            sceneType=scene_type,
            status="SUCCESS",
            title=t["title"].format(name=name),
            usageTransition=UsageTransition(**{"from": material.previousUse or "남은 소재", "to": t["to"]}),
            description=description,
            imageCaption=t["caption"].format(name=name),
            appliedFeatures=features[:3] or ["입력된 소재 특성"],
            combinedMaterials=list(t["combined"]),
            playExtensions=list(t["extensions"]),
            preUseChecks=checks,
            imageBase64=base64.b64encode(png).decode(),
            mimeType="image/png",
            qualityStatus="PASSED",
            attemptCount=1,
        )
