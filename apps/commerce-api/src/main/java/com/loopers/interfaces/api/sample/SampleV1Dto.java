package com.loopers.interfaces.api.sample;

import com.loopers.application.sample.SampleInfo;

import java.util.List;

public class SampleV1Dto {
    public record SampleListResponse(List<SampleInfo.Summary> samples) {
    }
}
