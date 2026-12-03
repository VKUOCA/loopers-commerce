import asyncio
import logging

from .config import settings
from .generators.base import ContentBlocked, ModelUnavailable, SceneGenerator
from .schemas import Material, SceneResult, SceneType

log = logging.getLogger(__name__)


class AllScenesUnavailable(Exception):
    """모든 장면이 모델 호출 불가 → HTTP 503 MODEL_UNAVAILABLE"""


async def run_scene(gen: SceneGenerator, material: Material, scene_type: SceneType, image_refs: list[str],
                    additional_prompt: str | None, other_titles: list[str]) -> SceneResult:
    """장면 하나. 어떤 실패든 SceneResult(FAILED)로 감싸서 다른 장면에 영향이 없게 한다."""
    try:
        result = await asyncio.wait_for(
            gen.generate_scene(material, scene_type, image_refs, additional_prompt, other_titles),
            timeout=settings.scene_timeout_seconds,
        )
        if result.status == "SUCCESS" and not (result.title and result.description and result.imageBase64):
            return SceneResult.failed(scene_type, "SCENE_INVALID_RESPONSE", "장면 응답 필수값이 비어 있습니다.",
                                      result.attemptCount)
        return result
    except ContentBlocked:
        return SceneResult.failed(scene_type, "AI_CONTENT_BLOCKED", "입력 내용으로는 장면을 만들 수 없습니다.")
    except ModelUnavailable as e:
        log.error("model unavailable: %s", e)
        return SceneResult.failed(scene_type, "MODEL_UNAVAILABLE", "AI 모델을 호출할 수 없습니다.")
    except asyncio.TimeoutError:
        return SceneResult.failed(scene_type, "AI_TIMEOUT", "장면 생성 시간이 초과됐습니다.")
    except Exception as e:  # noqa: BLE001
        log.exception("scene %s failed", scene_type.value)
        return SceneResult.failed(scene_type, "SCENE_GENERATION_FAILED", "장면 생성에 실패했습니다.")


async def run_scenes(gen: SceneGenerator, material: Material, scene_types: list[SceneType], image_refs: list[str],
                     additional_prompt: str | None) -> list[SceneResult]:
    # 세 장면 동시 생성 (장면 유형별 지침이 달라 서로 겹치지 않게 유도)
    unique = list(dict.fromkeys(scene_types))
    results = await asyncio.gather(*[
        run_scene(gen, material, t, image_refs, additional_prompt, [])
        for t in unique
    ])
    if results and all(r.error and r.error.code == "MODEL_UNAVAILABLE" for r in results):
        raise AllScenesUnavailable()
    return list(results)
