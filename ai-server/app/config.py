import os
from dataclasses import dataclass


@dataclass(frozen=True)
class Settings:
    # Spring Boot와 공유하는 내부 토큰 (BE의 AI_INTERNAL_TOKEN과 같은 값)
    internal_token: str = os.getenv("AI_INTERNAL_TOKEN", "change-me-internal-token")
    # mock: 외부 API 호출 없이 규칙 기반 텍스트 + 자리표시 이미지 / openai: 실제 생성
    provider: str = os.getenv("AI_PROVIDER", "mock").lower()
    openai_api_key: str | None = os.getenv("OPENAI_API_KEY")
    openai_text_model: str = os.getenv("OPENAI_TEXT_MODEL", "gpt-4o-mini")
    openai_image_model: str = os.getenv("OPENAI_IMAGE_MODEL", "gpt-image-1")
    image_size: str = os.getenv("IMAGE_SIZE", "1024x1024")
    image_quality: str = os.getenv("IMAGE_QUALITY", "medium")
    max_attempts: int = int(os.getenv("MAX_ATTEMPTS", "2"))
    # 장면 하나당 제한 시간(초). BE read timeout(기본 180초)보다 짧게
    scene_timeout_seconds: float = float(os.getenv("SCENE_TIMEOUT_SECONDS", "150"))


settings = Settings()
