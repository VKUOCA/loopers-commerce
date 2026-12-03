package com.loopers.support.error;

import lombok.Getter;

@Getter
public class CoreException extends RuntimeException {
    private final ErrorType errorType;
    private final String customMessage;
    /** 실패 응답의 result 에 담을 추가 정보 (fieldErrors, 재생성 실패 장면 등). 없으면 null */
    private final transient Object data;

    public CoreException(ErrorType errorType) {
        this(errorType, null);
    }

    public CoreException(ErrorType errorType, String customMessage) {
        this(errorType, customMessage, null);
    }

    public CoreException(ErrorType errorType, String customMessage, Object data) {
        super(customMessage != null ? customMessage : errorType.getMessage());
        this.errorType = errorType;
        this.customMessage = customMessage;
        this.data = data;
    }
}
