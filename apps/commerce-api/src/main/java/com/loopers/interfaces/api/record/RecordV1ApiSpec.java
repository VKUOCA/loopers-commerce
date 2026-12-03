package com.loopers.interfaces.api.record;

import com.loopers.application.record.RecordInfo;
import com.loopers.interfaces.api.ApiResponse;
import com.loopers.support.auth.Requester;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "06 · 내 탐색 기록", description = "로그인 필수. 결과 저장한 탐색만 보인다")
public interface RecordV1ApiSpec {

    @Operation(summary = "내 소재 목록 (601)", description = "q: 소재명 검색, sort: latest|oldest, page: 0부터")
    ApiResponse<RecordInfo.MaterialPage> getMaterials(String q, String sort, Integer page, Integer size,
                                                      @Parameter(hidden = true) Requester requester);

    @Operation(summary = "소재별 탐색 기록 목록 (602)")
    ApiResponse<RecordInfo.ExplorationList> getExplorations(Long materialId, @Parameter(hidden = true) Requester requester);

    @Operation(summary = "내 탐색 기록 삭제 (603)")
    ApiResponse<RecordInfo.Deleted> deleteExploration(Long explorationId, @Parameter(hidden = true) Requester requester);

    @Operation(summary = "내 탐색 선택 삭제 (604)", description = "1~50개. 하나라도 문제가 있으면 전체 거절")
    ApiResponse<RecordInfo.BulkDeleted> bulkDelete(RecordV1Dto.BulkDeleteRequest request,
                                                   @Parameter(hidden = true) Requester requester);

    @Operation(summary = "내 소재 전체 삭제 (605)", description = "소재 행은 남기고 하위 탐색·장면을 삭제 처리")
    ApiResponse<RecordInfo.MaterialDeleted> deleteMaterial(Long materialId, @Parameter(hidden = true) Requester requester);
}
