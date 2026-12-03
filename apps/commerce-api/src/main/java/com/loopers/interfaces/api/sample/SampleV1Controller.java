package com.loopers.interfaces.api.sample;

import com.loopers.application.sample.SampleFacade;
import com.loopers.application.sample.SampleInfo;
import com.loopers.interfaces.api.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/samples")
public class SampleV1Controller implements SampleV1ApiSpec {

    private final SampleFacade sampleFacade;

    @GetMapping
    @Override
    public ApiResponse<SampleV1Dto.SampleListResponse> getSamples() {
        return ApiResponse.success("샘플 목록 조회 성공", new SampleV1Dto.SampleListResponse(sampleFacade.list()));
    }

    @GetMapping("/{sampleId}")
    @Override
    public ApiResponse<SampleInfo.Detail> getSample(@PathVariable("sampleId") String sampleId) {
        return ApiResponse.success("샘플 상세 조회 성공", sampleFacade.get(sampleId));
    }
}
