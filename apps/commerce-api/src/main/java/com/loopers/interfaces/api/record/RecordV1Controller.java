package com.loopers.interfaces.api.record;

import com.loopers.application.record.RecordFacade;
import com.loopers.application.record.RecordInfo;
import com.loopers.interfaces.api.ApiResponse;
import com.loopers.support.auth.Requester;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/me")
public class RecordV1Controller implements RecordV1ApiSpec {

    private final RecordFacade recordFacade;

    @GetMapping("/materials")
    @Override
    public ApiResponse<RecordInfo.MaterialPage> getMaterials(@RequestParam(value = "q", required = false) String q,
                                                             @RequestParam(value = "sort", required = false) String sort,
                                                             @RequestParam(value = "page", required = false) Integer page,
                                                             @RequestParam(value = "size", required = false) Integer size,
                                                             Requester requester) {
        return ApiResponse.success("내 소재 목록 성공", recordFacade.materials(requester.requireUserId(), q, sort, page, size));
    }

    @GetMapping("/materials/{materialId}/explorations")
    @Override
    public ApiResponse<RecordInfo.ExplorationList> getExplorations(@PathVariable("materialId") Long materialId,
                                                                   Requester requester) {
        return ApiResponse.success("소재별 탐색 기록 목록 성공", recordFacade.explorations(requester.requireUserId(), materialId));
    }

    @DeleteMapping("/explorations/{explorationId}")
    @Override
    public ApiResponse<RecordInfo.Deleted> deleteExploration(@PathVariable("explorationId") Long explorationId,
                                                             Requester requester) {
        return ApiResponse.success("내 탐색 기록 삭제 성공", recordFacade.delete(requester.requireUserId(), explorationId));
    }

    @PostMapping("/explorations/bulk-delete")
    @Override
    public ApiResponse<RecordInfo.BulkDeleted> bulkDelete(@RequestBody RecordV1Dto.BulkDeleteRequest request,
                                                          Requester requester) {
        return ApiResponse.success("내 탐색 선택 삭제 성공",
            recordFacade.deleteAll(requester.requireUserId(), request.explorationIds()));
    }

    @DeleteMapping("/materials/{materialId}")
    @Override
    public ApiResponse<RecordInfo.MaterialDeleted> deleteMaterial(@PathVariable("materialId") Long materialId,
                                                                  Requester requester) {
        return ApiResponse.success("내 소재 전체 삭제 성공", recordFacade.deleteMaterial(requester.requireUserId(), materialId));
    }
}
