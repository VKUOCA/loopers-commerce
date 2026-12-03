package com.loopers.interfaces.api;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

/**
 * 자원도감 API 명세서 공통 응답 봉투: { isSuccess, code, message, result }
 * (전역 Jackson 설정이 NON_NULL 이어도 봉투의 네 필드는 항상 내려간다)
 */
@JsonInclude(JsonInclude.Include.ALWAYS)
@JsonPropertyOrder({"isSuccess", "code", "message", "result"})
public record ApiResponse<T>(
    @JsonProperty("isSuccess") boolean isSuccess,
    String code,
    String message,
    T result
) {
    public static ApiResponse<Object> success() {
        return new ApiResponse<>(true, "SUCCESS200", "요청이 처리되었습니다.", null);
    }

    public static <T> ApiResponse<T> success(T result) {
        return new ApiResponse<>(true, "SUCCESS200", "요청이 처리되었습니다.", result);
    }

    public static <T> ApiResponse<T> success(String message, T result) {
        return new ApiResponse<>(true, "SUCCESS200", message, result);
    }

    public static <T> ApiResponse<T> created(String message, T result) {
        return new ApiResponse<>(true, "SUCCESS201", message, result);
    }

    public static ApiResponse<Object> fail(String code, String message) {
        return new ApiResponse<>(false, code, message, null);
    }

    public static ApiResponse<Object> fail(String code, String message, Object result) {
        return new ApiResponse<>(false, code, message, result);
    }
}
