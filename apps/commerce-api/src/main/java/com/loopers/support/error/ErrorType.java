package com.loopers.support.error;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

/**
 * 자원도감 API 명세서 v1.2 '4. Common Errors' + 기능별 Error Code.
 * code 는 응답 봉투의 code 값으로 그대로 내려간다.
 */
@Getter
@RequiredArgsConstructor
public enum ErrorType {
    /** 범용 에러 */
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "SERVER_ERROR", "일시적인 오류가 발생했습니다."),
    BAD_REQUEST(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "잘못된 요청입니다."),
    NOT_FOUND(HttpStatus.NOT_FOUND, "NOT_FOUND", "존재하지 않는 요청입니다."),
    CONFLICT(HttpStatus.CONFLICT, "CONFLICT", "이미 존재하는 리소스입니다."),

    /** 400 */
    INVALID_MATERIAL_INPUT(HttpStatus.BAD_REQUEST, "INVALID_MATERIAL_INPUT", "소재 정보를 확인해 주세요."),
    CONSENT_REQUIRED(HttpStatus.BAD_REQUEST, "CONSENT_REQUIRED", "외부 AI 처리에 동의해야 장면을 만들 수 있어요."),
    INVALID_EMAIL_FORMAT(HttpStatus.BAD_REQUEST, "INVALID_EMAIL_FORMAT", "이메일 형식을 확인해 주세요."),
    INVALID_PASSWORD(HttpStatus.BAD_REQUEST, "INVALID_PASSWORD", "비밀번호는 8~64자, 영문과 숫자를 모두 포함해야 해요."),
    PASSWORD_CONFIRM_MISMATCH(HttpStatus.BAD_REQUEST, "PASSWORD_CONFIRM_MISMATCH", "비밀번호 확인이 일치하지 않아요."),
    RESULT_NOT_COMPLETE(HttpStatus.BAD_REQUEST, "RESULT_NOT_COMPLETE", "실패한 장면을 다시 만든 뒤 저장할 수 있어요."),

    /** 401 / 403 */
    AUTH_REQUIRED(HttpStatus.UNAUTHORIZED, "AUTH_REQUIRED", "로그인이 필요해요."),
    INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", "이메일 또는 비밀번호가 일치하지 않습니다."),
    RESULT_ACCESS_DENIED(HttpStatus.FORBIDDEN, "RESULT_ACCESS_DENIED", "접근 권한이 없어요."),

    /** 404 */
    SAMPLE_NOT_FOUND(HttpStatus.NOT_FOUND, "SAMPLE_NOT_FOUND", "샘플을 찾을 수 없어요."),
    UPLOAD_NOT_FOUND(HttpStatus.NOT_FOUND, "UPLOAD_NOT_FOUND", "업로드한 파일을 찾을 수 없어요."),
    MATERIAL_NOT_FOUND(HttpStatus.NOT_FOUND, "MATERIAL_NOT_FOUND", "소재를 찾을 수 없어요."),
    EXPLORATION_NOT_FOUND(HttpStatus.NOT_FOUND, "EXPLORATION_NOT_FOUND", "탐색 기록을 찾을 수 없어요."),

    /** 409 / 410 */
    DUPLICATE_REQUEST(HttpStatus.CONFLICT, "DUPLICATE_REQUEST", "같은 요청이 이미 처리 중이에요."),
    EMAIL_ALREADY_REGISTERED(HttpStatus.CONFLICT, "EMAIL_ALREADY_REGISTERED", "이미 가입된 이메일이에요."),
    RESULT_ALREADY_OWNED(HttpStatus.CONFLICT, "RESULT_ALREADY_OWNED", "다른 계정에 이미 연결된 결과예요."),
    GUEST_RESULT_EXPIRED(HttpStatus.GONE, "GUEST_RESULT_EXPIRED", "임시 결과 보관 기간이 지났어요."),

    /** 413 / 415 */
    IMAGE_TOO_LARGE(HttpStatus.PAYLOAD_TOO_LARGE, "IMAGE_TOO_LARGE", "사진은 장당 10MB 이하만 올릴 수 있어요."),
    INVALID_IMAGE_FORMAT(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "INVALID_IMAGE_FORMAT", "JPG 또는 PNG 파일만 올릴 수 있어요."),

    /** 422 / 429 */
    AI_CONTENT_BLOCKED(HttpStatus.UNPROCESSABLE_ENTITY, "AI_CONTENT_BLOCKED", "입력 내용으로는 장면을 만들 수 없어요. 내용을 바꿔 다시 시도해 주세요."),
    AI_RATE_LIMITED(HttpStatus.TOO_MANY_REQUESTS, "AI_RATE_LIMITED", "생성 요청이 많아요. 잠시 후 다시 시도해 주세요."),
    GUEST_RATE_LIMITED(HttpStatus.TOO_MANY_REQUESTS, "GUEST_RATE_LIMITED", "요청이 많아요. 잠시 후 다시 시도해 주세요."),
    LOGIN_RATE_LIMITED(HttpStatus.TOO_MANY_REQUESTS, "LOGIN_RATE_LIMITED", "로그인 시도가 많아요. 잠시 후 다시 시도해 주세요."),
    SIGNUP_RATE_LIMITED(HttpStatus.TOO_MANY_REQUESTS, "SIGNUP_RATE_LIMITED", "가입 시도가 많아요. 잠시 후 다시 시도해 주세요."),

    /** 5xx */
    AI_GENERATION_FAILED(HttpStatus.BAD_GATEWAY, "AI_GENERATION_FAILED", "장면 생성에 실패했어요."),
    SCENE_GENERATION_FAILED(HttpStatus.BAD_GATEWAY, "SCENE_GENERATION_FAILED", "장면 생성에 실패했어요."),
    SCENE_INVALID_RESPONSE(HttpStatus.BAD_GATEWAY, "SCENE_INVALID_RESPONSE", "장면 생성 결과가 올바르지 않아요."),
    AI_SERVER_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "AI_SERVER_UNAVAILABLE", "AI 서버에 연결할 수 없어요."),
    AI_DISABLED(HttpStatus.SERVICE_UNAVAILABLE, "AI_DISABLED", "지금은 AI 생성 기능을 잠시 꺼 두었어요. 샘플 결과로 먼저 둘러봐 주세요."),
    AI_TIMEOUT(HttpStatus.GATEWAY_TIMEOUT, "AI_TIMEOUT", "장면 생성 시간이 초과됐어요."),
    SCENE_IMAGE_SAVE_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "SCENE_IMAGE_SAVE_FAILED", "생성 이미지를 저장하지 못했어요."),
    RESULT_SAVE_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "RESULT_SAVE_FAILED", "결과를 저장하지 못했어요.");

    private final HttpStatus status;
    private final String code;
    private final String message;

    /** AI 서버·장면 오류 코드 문자열 → ErrorType (모르는 코드는 SCENE_GENERATION_FAILED) */
    public static ErrorType fromCode(String code) {
        for (ErrorType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return SCENE_GENERATION_FAILED;
    }
}
