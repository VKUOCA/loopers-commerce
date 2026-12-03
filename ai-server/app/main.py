"""자원도감 AI 서버 (Spring Boot 전용 내부 API). 외부에 포트를 열지 않는다."""
import hmac
import logging

from fastapi import Depends, FastAPI, Header, Request
from fastapi.exceptions import RequestValidationError
from fastapi.responses import JSONResponse
from starlette.exceptions import HTTPException as StarletteHTTPException

from .config import settings
from .generators import get_generator
from .schemas import GenerateRequest, GenerateResult, GenerateSceneRequest, fail, ok
from .service import AllScenesUnavailable, run_scene, run_scenes

logging.basicConfig(level=logging.INFO, format="%(asctime)s %(levelname)s %(name)s %(message)s")

app = FastAPI(title="자원도감 AI 서버", version="0.1.0", docs_url="/docs")
generator = get_generator()


class InternalAccessDenied(Exception):
    pass


def verify_token(x_internal_token: str | None = Header(default=None)) -> None:
    if not x_internal_token or not hmac.compare_digest(x_internal_token, settings.internal_token):
        raise InternalAccessDenied()


@app.exception_handler(InternalAccessDenied)
async def _denied(_: Request, __: InternalAccessDenied):
    return JSONResponse(status_code=403, content=fail("INTERNAL_ACCESS_DENIED", "내부 호출 토큰이 올바르지 않습니다."))


@app.exception_handler(AllScenesUnavailable)
async def _unavailable(_: Request, __: AllScenesUnavailable):
    return JSONResponse(status_code=503, content=fail("MODEL_UNAVAILABLE", "AI 모델을 호출할 수 없습니다."))


@app.exception_handler(RequestValidationError)
async def _invalid(_: Request, exc: RequestValidationError):
    return JSONResponse(status_code=400, content={
        **fail("INVALID_REQUEST", "요청 값을 확인해 주세요."),
        "result": {"fieldErrors": {".".join(str(p) for p in e["loc"][1:]): e["msg"] for e in exc.errors()}},
    })


@app.exception_handler(StarletteHTTPException)
async def _http(_: Request, exc: StarletteHTTPException):
    return JSONResponse(status_code=exc.status_code, content=fail("HTTP_" + str(exc.status_code), str(exc.detail)))


@app.get("/health")
async def health():
    return {"status": "ok", "provider": settings.provider}


@app.post("/api/v1/internal/ai/generate", dependencies=[Depends(verify_token)])
async def generate(req: GenerateRequest):
    """702 세 장면 생성 — 장면별 SUCCESS/FAILED, 전체 상태는 BE가 계산"""
    scenes = await run_scenes(generator, req.material, req.sceneTypes, req.imageRefs, req.additionalPrompt)
    return ok("FastAPI 세 장면 생성 (내부) 성공", GenerateResult(requestId=req.requestId, scenes=scenes))


@app.post("/api/v1/internal/ai/generate-scene", dependencies=[Depends(verify_token)])
async def generate_scene(req: GenerateSceneRequest):
    """703 한 장면 생성 — 응답 필드는 702 scenes[] 항목 + requestId"""
    others = [o.title for o in req.otherScenes if o.title]
    scene = await run_scene(generator, req.material, req.sceneType, req.imageRefs, req.additionalPrompt, others)
    if scene.error and scene.error.code == "MODEL_UNAVAILABLE":
        raise AllScenesUnavailable()
    payload = {"requestId": req.requestId, **scene.model_dump(by_alias=True)}
    return ok("FastAPI 한 장면 생성 (내부) 성공", payload)
