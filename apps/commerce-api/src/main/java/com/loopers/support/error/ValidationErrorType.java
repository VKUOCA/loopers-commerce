package com.loopers.support.error;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 요청 DTO 의 Bean Validation 실패 시 내려줄 ErrorType 지정 (기본 BAD_REQUEST)
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidationErrorType {
    ErrorType value();
}
