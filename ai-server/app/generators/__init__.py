from ..config import settings
from .base import SceneGenerator


def get_generator() -> SceneGenerator:
    if settings.provider == "openai":
        from .openai_gen import OpenAIGenerator
        return OpenAIGenerator()
    from .mock import MockGenerator
    return MockGenerator()
