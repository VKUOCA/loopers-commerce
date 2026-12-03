"""Spring Boot ↔ FastAPI 내부 계약 (명세 702 / 703). 필드명은 camelCase 그대로."""
from __future__ import annotations

from enum import Enum
from typing import Any, Generic, Optional, TypeVar

from pydantic import BaseModel, ConfigDict, Field


class SceneType(str, Enum):
    EXPLORE = "EXPLORE"      # 탐색
    TRANSFORM = "TRANSFORM"  # 변형
    COMBINE = "COMBINE"      # 조합


class Material(BaseModel):
    """사용자가 직접 입력한 소재 정보 (205와 같은 필드). AI 추정값 아님."""
    model_config = ConfigDict(extra="ignore")

    description: str
    name: Optional[str] = None
    previousUse: Optional[str] = None
    materialTypes: list[str] = Field(default_factory=list)
    materialTypeOther: Optional[str] = None
    shapes: list[str] = Field(default_factory=list)
    shapeOther: Optional[str] = None
    sizeThickness: Optional[str] = None
    color: Optional[str] = None
    features: list[str] = Field(default_factory=list)
    featureOther: Optional[str] = None
    intendedActivity: Optional[str] = None
    constraints: Optional[str] = None


class OtherScene(BaseModel):
    sceneType: SceneType
    title: Optional[str] = None


class GenerateRequest(BaseModel):
    requestId: str
    materialId: int
    material: Material
    imageRefs: list[str] = Field(min_length=1, max_length=5)
    sceneTypes: list[SceneType] = Field(min_length=1, max_length=3)
    additionalPrompt: Optional[str] = None


class GenerateSceneRequest(BaseModel):
    requestId: str
    sceneType: SceneType
    material: Material
    imageRefs: list[str] = Field(min_length=1, max_length=5)
    additionalPrompt: Optional[str] = None
    otherScenes: list[OtherScene] = Field(default_factory=list)


class UsageTransition(BaseModel):
    from_: str = Field(alias="from")
    to: str

    model_config = ConfigDict(populate_by_name=True)


class SceneError(BaseModel):
    code: str
    message: str


class SceneResult(BaseModel):
    sceneType: SceneType
    status: str  # SUCCESS / FAILED
    title: Optional[str] = None
    usageTransition: Optional[UsageTransition] = None
    description: Optional[str] = None
    imageCaption: Optional[str] = None
    appliedFeatures: list[str] = Field(default_factory=list)
    combinedMaterials: list[str] = Field(default_factory=list)
    playExtensions: list[str] = Field(default_factory=list)
    preUseChecks: list[str] = Field(default_factory=list)
    imageBase64: Optional[str] = None
    mimeType: Optional[str] = None
    qualityStatus: Optional[str] = None
    qualityReason: Optional[str] = None
    attemptCount: Optional[int] = None
    error: Optional[SceneError] = None

    @classmethod
    def failed(cls, scene_type: SceneType, code: str, message: str, attempts: int | None = None) -> "SceneResult":
        return cls(sceneType=scene_type, status="FAILED", attemptCount=attempts,
                   error=SceneError(code=code, message=message))


class GenerateResult(BaseModel):
    requestId: str
    scenes: list[SceneResult]


T = TypeVar("T")


class Envelope(BaseModel, Generic[T]):
    isSuccess: bool
    code: str
    message: str
    result: Optional[T] = None


def ok(message: str, result: Any) -> dict:
    payload = result.model_dump(by_alias=True) if isinstance(result, BaseModel) else result
    return {"isSuccess": True, "code": "SUCCESS200", "message": message, "result": payload}


def fail(code: str, message: str) -> dict:
    return {"isSuccess": False, "code": code, "message": message, "result": None}
