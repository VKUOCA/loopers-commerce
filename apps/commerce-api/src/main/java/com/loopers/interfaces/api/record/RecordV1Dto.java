package com.loopers.interfaces.api.record;

import java.util.List;

public class RecordV1Dto {
    public record BulkDeleteRequest(List<Long> explorationIds) {
    }
}
