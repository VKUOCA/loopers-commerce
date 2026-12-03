"""OpenAI 기반 생성기: 텍스트(비전 입력) → 이미지. 모델명은 환경 변수로 교체."""
import json
import logging

import openai
from openai import AsyncOpenAI

from ..config import settings
from ..prompts import IMAGE_STYLE, SYSTEM_PROMPT, user_prompt
from ..schemas import Material, SceneResult, SceneType, UsageTransition
from .base import ContentBlocked, ModelUnavailable, SceneGenerator

log = logging.getLogger(__name__)

REQUIRED = ("title", "description")


class OpenAIGenerator(SceneGenerator):
    def __init__(self) -> None:
        if not settings.openai_api_key:
            raise RuntimeError("AI_PROVIDER=openai 이면 OPENAI_API_KEY가 필요합니다.")
        self.client = AsyncOpenAI(api_key=settings.openai_api_key, timeout=settings.scene_timeout_seconds)

    async def generate_scene(self, material: Material, scene_type: SceneType, image_refs: list[str],
                             additional_prompt: str | None, other_titles: list[str]) -> SceneResult:
        last_reason = None
        for attempt in range(1, settings.max_attempts + 1):
            try:
                idea = await self._idea(material, scene_type, image_refs, additional_prompt, other_titles)
                missing = [k for k in REQUIRED if not str(idea.get(k) or "").strip()]
                if missing:
                    last_reason = f"필수값 누락: {', '.join(missing)}"
                    continue
                image_b64 = await self._image(idea, material)
                usage = idea.get("usageTransition") or {}
                return SceneResult(
                    sceneType=scene_type,
                    status="SUCCESS",
                    title=str(idea["title"])[:200],
                    usageTransition=UsageTransition(**{"from": str(usage.get("from") or material.previousUse or "남은 소재"),
                                                       "to": str(usage.get("to") or "놀이 재료")}),
                    description=str(idea["description"]),
                    imageCaption=idea.get("imageCaption"),
                    appliedFeatures=_strs(idea.get("appliedFeatures")),
                    combinedMaterials=_strs(idea.get("combinedMaterials")),
                    playExtensions=_strs(idea.get("playExtensions")),
                    preUseChecks=_strs(idea.get("preUseChecks")),
                    imageBase64=image_b64,
                    mimeType="image/png",
                    qualityStatus="PASSED",
                    qualityReason=None,
                    attemptCount=attempt,
                )
            except openai.BadRequestError as e:
                if _is_blocked(e):
                    raise ContentBlocked(str(e)) from e
                last_reason = str(e)
            except (openai.AuthenticationError, openai.PermissionDeniedError, openai.APIConnectionError) as e:
                raise ModelUnavailable(str(e)) from e
            except (openai.RateLimitError, openai.APITimeoutError, openai.InternalServerError, json.JSONDecodeError) as e:
                last_reason = str(e)
            log.warning("scene %s attempt %s failed: %s", scene_type.value, attempt, last_reason)
        return SceneResult.failed(scene_type, "SCENE_GENERATION_FAILED", "장면 생성에 실패했습니다.",
                                  settings.max_attempts)

    async def _idea(self, material: Material, scene_type: SceneType, image_refs: list[str],
                    additional_prompt: str | None, other_titles: list[str]) -> dict:
        content: list[dict] = [{"type": "text", "text": user_prompt(material, scene_type, additional_prompt, other_titles)}]
        for url in image_refs[:5]:
            content.append({"type": "image_url", "image_url": {"url": url, "detail": "low"}})
        res = await self.client.chat.completions.create(
            model=settings.openai_text_model,
            messages=[{"role": "system", "content": SYSTEM_PROMPT}, {"role": "user", "content": content}],
            response_format={"type": "json_object"},
            temperature=0.9,
        )
        return json.loads(res.choices[0].message.content or "{}")

    async def _image(self, idea: dict, material: Material) -> str:
        prompt = f"{idea.get('imagePrompt') or idea['title']}. Material: {material.description}. {IMAGE_STYLE}"
        res = await self.client.images.generate(
            model=settings.openai_image_model,
            prompt=prompt[:3000],
            size=settings.image_size,
            quality=settings.image_quality,
            n=1,
        )
        b64 = res.data[0].b64_json
        if not b64:
            raise json.JSONDecodeError("empty image", "", 0)
        return b64


def _strs(value) -> list[str]:
    if not isinstance(value, list):
        return []
    return [str(v) for v in value if str(v).strip()]


def _is_blocked(e: Exception) -> bool:
    text = str(e).lower()
    return "safety" in text or "moderation" in text or "content_policy" in text
