package com.loopers.domain.exploration;

/** PENDING / PROCESSING 은 비동기 전환(배포 확장) 때만 사용. MVP 동기 응답은 나머지 셋 */
public enum ExplorationStatus {
    PENDING, PROCESSING, COMPLETED, PARTIAL_SUCCESS, FAILED
}
