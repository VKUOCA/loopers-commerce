# 자원도감 백엔드 (Loopers Spring Java 템플릿 기반)

자원도감 API 명세서 v1.2 (2026-12-01 확정본) MVP 범위를 Loopers 템플릿 구조로 구현했습니다.

```
Root
├── apps
│   └── 📦 commerce-api      Spring Boot — 클라이언트 API (브라우저 → BE)
├── modules
│   └── 📦 jpa               BaseEntity, DataSource, QueryDSL (템플릿 그대로)
├── supports                 jackson / logging / monitoring (템플릿 그대로)
├── ai-server                FastAPI — BE 만 부르는 내부 AI 서버 (Gradle 모듈 아님)
├── docker
│   ├── infra-compose.yml    로컬 MySQL (템플릿)
│   └── app-compose.yml      배포용 MySQL + commerce-api + ai-server
└── http/commerce-api/zaone-v1.http   IntelliJ HTTP 요청 모음
```

## 패키지 구조 (commerce-api)

템플릿의 레이어 규칙을 그대로 따릅니다. `interfaces → application → domain ← infrastructure`

| 레이어 | 내용 |
|---|---|
| `interfaces/api/{도메인}` | `XxxV1Controller` + `XxxV1ApiSpec`(Swagger) + `XxxV1Dto` |
| `application/{도메인}` | `XxxFacade` (여러 도메인 조합, AI 호출처럼 트랜잭션 밖 작업), `XxxInfo` |
| `domain/{도메인}` | `XxxModel`(엔티티, `BaseEntity` 상속), `XxxService`, `XxxRepository`(인터페이스), 포트(`PlayGenerator`, `FileStorage`) |
| `infrastructure/{도메인}` | `XxxJpaRepository` + `XxxRepositoryImpl`, S3/로컬 저장소, FastAPI 클라이언트, 샘플 JSON |
| `support` | `ErrorType`/`CoreException`, 게스트·로그인 식별(`Requester`), 요청 제한, 멱등 키, CORS |

도메인: `sample` · `upload` · `material` · `exploration` · `user` · `record`(내 탐색 기록)

## 실행

```shell
docker-compose -f ./docker/infra-compose.yml up        # 로컬 MySQL (템플릿과 동일)
./gradlew :apps:commerce-api:bootRun                  # local 프로필, 업로드는 디스크 저장소

cd ai-server && pip install -r requirements.txt
AI_INTERNAL_TOKEN=change-me-internal-token uvicorn app.main:app --port 8000   # mock 생성기
```

- Swagger: http://localhost:8080/swagger-ui.html
- local 프로필에서는 업로드 URL이 `http://localhost:8080/api/v1/local-storage/...` 로 나와 S3 없이 FE 업로드 흐름 테스트 가능
- 테스트: `./gradlew test` (Testcontainers라 Docker 필요), AI 서버는 `cd ai-server && pytest`

## 배포 (Lightsail)

```shell
cp docker/.env.example docker/.env    # 값 채우기
docker compose -f docker/app-compose.yml --env-file docker/.env up -d --build
```

- `ai-server`는 외부 포트를 열지 않음. `/api/v1/internal/**` 은 BE에서만 호출
- 앞에 nginx를 두면 `proxy_read_timeout 200s` 이상 (동기 생성)
- S3 버킷은 퍼블릭 차단 유지, CORS에 FE 오리진의 `PUT`·`GET` 허용
- FE는 `credentials: 'include'`로 호출해야 쿠키(`guest_session`, `auth_session`)가 붙음. FE·BE를 같은 사이트(예: `kakaozaone.site` / `api.kakaozaone.site`)로
- AI 끄기: `AI_ENABLED=false` → 생성 API가 503 `AI_DISABLED` + 안내 문구. 또는 `AI_PROVIDER=mock`
- 템플릿 `jpa.yml`의 prd는 `ddl-auto: none`이라 첫 배포는 `DDL_AUTO=update`로 테이블 생성

## 구현한 API

| 번호 | API |
|---|---|
| 101·102 | `GET /api/v1/samples`, `GET /api/v1/samples/{sampleId}` |
| 201 | `POST /api/v1/guest-sessions` (신규 201 / 기존 쿠키 유효 200) |
| 202·203 | `POST /api/v1/uploads`, `POST /api/v1/uploads/{assetId}/complete` |
| 204~207 | `GET /api/v1/material-categories`, `POST /api/v1/materials`, `GET·PATCH /api/v1/materials/{materialId}` |
| 401~403 | `POST /api/v1/materials/{materialId}/explorations`, `GET /api/v1/explorations/{id}`, `POST .../scenes/{sceneType}/regenerate` |
| 501~505 | `/api/v1/auth/signup · login · me · logout`, `POST /api/v1/explorations/{id}/save` |
| 601~605 | `/api/v1/me/materials`, `.../{materialId}/explorations`, `DELETE /me/explorations/{id}`, `POST /me/explorations/bulk-delete`, `DELETE /me/materials/{id}` |
| 702·703 | ai-server `POST /api/v1/internal/ai/generate`, `/generate-scene` (X-Internal-Token) |

MVP 제외 확정(AI 분석 301~303, 이메일 인증, 비밀번호 재설정, PDF, 비동기 jobs)과 803 Notion 동기화는 넣지 않았습니다.

## 템플릿에서 바꾼 부분

- **`ApiResponse`** — 템플릿의 `{meta, data}` 대신 명세서의 `{isSuccess, code, message, result}`. 팩토리 메서드 형태는 유지
- **`ErrorType`** — 명세 오류 코드 추가. 범용 코드도 명세에 맞춤 (`BAD_REQUEST` → `INVALID_REQUEST`, `INTERNAL_ERROR` → `SERVER_ERROR`)
- **`CoreException`** — 실패 응답 `result`에 담을 `data` 추가 (fieldErrors, 재생성 실패 장면)
- **`ApiControllerAdvice`** — Bean Validation(`MethodArgumentNotValidException`) 처리 추가
- **`EntitySaver`** — `BaseEntity.id` 기본값이 `0L`이라 Spring Data `save()`가 새 엔티티를 merge(사본 생성)로 처리함. 하위 컬렉션 id가 안 채워지는 문제가 있어 새 엔티티는 `persist` 하도록 RepositoryImpl에서 사용
- 예시(`example`) 도메인과 테스트는 삭제

## 명세에서 BE 재량으로 정한 부분 (팀 공유 필요)

1. 회원가입하면 바로 로그인됨 (저장 흐름 C0-1 → 저장이 끊기지 않게). 게스트 데이터도 이때 계정으로 이전
2. 세 장면이 모두 실패해도 탐색은 201 + `status: FAILED`로 생성. AI 서버 연결 자체가 안 되면 탐색 없이 503/504
3. 장면 재생성 실패 → HTTP 502 + 장면 오류 코드, `result`에 실패 정보. 기존 성공 장면 유지
4. 재생성 추가 조건은 생성 이력(`materials_play_scene_generation.additional_prompt`)에 저장 (11/29 기획). 비워 보내면 탐색 당시 조건을 AI에 이어서 전달
5. 저장(503): 다른 계정 소유면 409 `RESULT_ALREADY_OWNED`, 게스트 쿠키 불일치면 403
6. 계정에 연결 안 된 게스트 결과는 7일 지나면 410 (DB에서 지우지는 않음 — 미저장 결과 분석용으로 보관)
7. 603·605 응답: `{explorationId, deletedAt}`, `{materialId, deletedExplorationCount}`
8. 신규 오류 코드 `AI_DISABLED`(503), 비밀번호 정책 8~64자 영문+숫자
9. 요청 제한(서버 메모리): AI 생성 시간당 20회/사용자, 게스트 세션 시간당 30회/IP, 로그인 10분 10회, 가입 시간당 10회

## ERD와 다른 점 (ERDCloud 반영 필요)

- 모든 테이블에 `BaseEntity`의 `created_at`, `updated_at`, `deleted_at` (템플릿 규칙). `materials.deleted_at`은 사용 안 함
- `materials.previous_use` 추가 (API previousUse 저장용)
- `materials_play_scene_generation`에 `additional_prompt`, `quality_reason`, `attempt_count`, `error_code`, `error_message`
- JSON 컬럼은 TEXT(JSON 문자열)로 매핑

## 알아둘 점

- 로그인 세션·임시 업로드·멱등 키·요청 제한이 서버 메모리라 **재시작하면 로그인이 풀림**. 서버 1대 MVP 기준
- `samples.json`의 샘플 문구는 자리 채움용 초안 → 팀 확정본으로 교체
- `ai-server/app/prompts.py`가 프롬프트, `generators/`가 생성기. AI 파트 파이프라인은 `SceneGenerator.generate_scene` 하나만 구현하면 연결됨
