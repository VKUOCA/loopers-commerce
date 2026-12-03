package com.loopers.application.record;

import java.util.List;

public class RecordInfo {

    public record MaterialCard(Long materialId, String name, List<String> materialTypes,
                               long explorationCount, String lastExploredAt) {
    }

    public record MaterialPage(List<MaterialCard> items, int page, int size, long totalElements) {
    }

    public record ExplorationItem(Long explorationId, int sequence, String additionalPrompt,
                                  String createdAt, String savedAt, String status) {
    }

    public record ExplorationList(Long materialId, List<ExplorationItem> items) {
    }

    public record Deleted(Long explorationId, String deletedAt) {
    }

    public record BulkDeleted(int deletedCount, List<Long> deletedIds) {
    }

    public record MaterialDeleted(Long materialId, int deletedExplorationCount) {
    }
}
