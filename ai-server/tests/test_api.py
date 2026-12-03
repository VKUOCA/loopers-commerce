import base64
import os

os.environ.setdefault("AI_INTERNAL_TOKEN", "test-token")
os.environ.setdefault("AI_PROVIDER", "mock")

from fastapi.testclient import TestClient  # noqa: E402

from app import main  # noqa: E402
from app.generators.base import ModelUnavailable, SceneGenerator  # noqa: E402
from app.schemas import SceneResult  # noqa: E402

client = TestClient(main.app)
H = {"X-Internal-Token": "test-token"}

MATERIAL = {
    "description": "원단을 감을 때 사용하던 종이관입니다.",
    "name": "종이관",
    "previousUse": "원단을 감는 용도",
    "materialTypes": ["종이·판지"],
    "shapes": ["원통·관형"],
    "features": ["단단함", "속이 비어 있음"],
    "intendedActivity": "유아 놀이",
    "constraints": "절단면 확인 필요",
}

GEN_BODY = {
    "requestId": "req_002",
    "materialId": 101,
    "material": MATERIAL,
    "imageRefs": ["https://example.invalid/a.jpg"],
    "sceneTypes": ["EXPLORE", "TRANSFORM", "COMBINE"],
    "additionalPrompt": None,
}


def test_token_required():
    r = client.post("/api/v1/internal/ai/generate", json=GEN_BODY)
    assert r.status_code == 403
    assert r.json() == {"isSuccess": False, "code": "INTERNAL_ACCESS_DENIED",
                        "message": "내부 호출 토큰이 올바르지 않습니다.", "result": None}
    r = client.post("/api/v1/internal/ai/generate", json=GEN_BODY, headers={"X-Internal-Token": "wrong"})
    assert r.status_code == 403


def test_generate_three_scenes_contract():
    r = client.post("/api/v1/internal/ai/generate", json=GEN_BODY, headers=H)
    assert r.status_code == 200
    body = r.json()
    assert body["isSuccess"] is True and body["code"] == "SUCCESS200"
    res = body["result"]
    assert res["requestId"] == "req_002"
    assert [s["sceneType"] for s in res["scenes"]] == ["EXPLORE", "TRANSFORM", "COMBINE"]
    for s in res["scenes"]:
        assert s["status"] == "SUCCESS"
        assert set(s["usageTransition"].keys()) == {"from", "to"}
        for k in ("appliedFeatures", "combinedMaterials", "playExtensions", "preUseChecks"):
            assert isinstance(s[k], list)
        assert s["mimeType"] == "image/png"
        assert base64.b64decode(s["imageBase64"])[:4] == b"\x89PNG"
        assert s["error"] is None


def test_generate_scene_contract():
    body = {
        "requestId": "req_003",
        "sceneType": "TRANSFORM",
        "material": MATERIAL,
        "imageRefs": ["https://example.invalid/a.jpg"],
        "additionalPrompt": "자르지 않는 놀이",
        "otherScenes": [{"sceneType": "EXPLORE", "title": "관으로 소리 주고받기"}],
    }
    r = client.post("/api/v1/internal/ai/generate-scene", json=body, headers=H)
    assert r.status_code == 200
    res = r.json()["result"]
    assert res["requestId"] == "req_003"
    assert res["sceneType"] == "TRANSFORM"
    assert res["status"] == "SUCCESS"
    assert "자르지 않는 놀이" in res["description"]


def test_validation_error_envelope():
    bad = dict(GEN_BODY, sceneTypes=["NOPE"])
    r = client.post("/api/v1/internal/ai/generate", json=bad, headers=H)
    assert r.status_code == 400
    assert r.json()["code"] == "INVALID_REQUEST"


class PartialGen(SceneGenerator):
    async def generate_scene(self, material, scene_type, image_refs, additional_prompt, other_titles):
        if scene_type.value == "TRANSFORM":
            raise RuntimeError("boom")
        return await main.get_generator().generate_scene(material, scene_type, image_refs, additional_prompt, other_titles)


class DownGen(SceneGenerator):
    async def generate_scene(self, *args, **kwargs):
        raise ModelUnavailable("no key")


class EmptyGen(SceneGenerator):
    async def generate_scene(self, material, scene_type, *args):
        return SceneResult(sceneType=scene_type, status="SUCCESS", title="제목만")


def test_partial_failure_keeps_other_scenes(monkeypatch):
    monkeypatch.setattr(main, "generator", PartialGen())
    res = client.post("/api/v1/internal/ai/generate", json=GEN_BODY, headers=H).json()["result"]
    statuses = {s["sceneType"]: s["status"] for s in res["scenes"]}
    assert statuses == {"EXPLORE": "SUCCESS", "TRANSFORM": "FAILED", "COMBINE": "SUCCESS"}
    failed = next(s for s in res["scenes"] if s["sceneType"] == "TRANSFORM")
    assert failed["error"]["code"] == "SCENE_GENERATION_FAILED"
    assert failed["imageBase64"] is None and failed["mimeType"] is None


def test_all_unavailable_returns_503(monkeypatch):
    monkeypatch.setattr(main, "generator", DownGen())
    r = client.post("/api/v1/internal/ai/generate", json=GEN_BODY, headers=H)
    assert r.status_code == 503
    assert r.json()["code"] == "MODEL_UNAVAILABLE"


def test_missing_required_fields_marked_invalid(monkeypatch):
    monkeypatch.setattr(main, "generator", EmptyGen())
    res = client.post("/api/v1/internal/ai/generate", json=GEN_BODY, headers=H).json()["result"]
    assert all(s["status"] == "FAILED" and s["error"]["code"] == "SCENE_INVALID_RESPONSE" for s in res["scenes"])
