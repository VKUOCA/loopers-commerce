package com.loopers.domain.exploration;

/** 쓰임의 변화 {from, to}. DB usage_change 에는 JSON 문자열로 저장 */
public record UsageTransition(String from, String to) {
}
