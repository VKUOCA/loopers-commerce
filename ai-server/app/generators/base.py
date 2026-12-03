from abc import ABC, abstractmethod

from ..schemas import Material, SceneResult, SceneType


class ModelUnavailable(Exception):
    """모델 자체를 호출할 수 없을 때 (키 오류, 네트워크 등) → 장면 실패 코드 MODEL_UNAVAILABLE"""


class ContentBlocked(Exception):
    """입력이 정책상 생성 불가 → AI_CONTENT_BLOCKED (재시도해도 같은 결과)"""


class SceneGenerator(ABC):
    """장면 하나 생성. 실패는 예외 대신 SceneResult.failed 로 돌려도 되고, 위 예외를 던져도 된다."""

    @abstractmethod
    async def generate_scene(
        self,
        material: Material,
        scene_type: SceneType,
        image_refs: list[str],
        additional_prompt: str | None,
        other_titles: list[str],
    ) -> SceneResult:
        ...
