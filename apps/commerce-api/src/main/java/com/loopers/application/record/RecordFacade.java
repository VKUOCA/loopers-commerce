package com.loopers.application.record;

import com.loopers.domain.exploration.ExplorationModel;
import com.loopers.domain.exploration.ExplorationService;
import com.loopers.domain.material.MaterialService;
import com.loopers.support.time.Times;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 내 탐색 기록 (명세 601~605). 저장(saved_at)됐고 삭제되지 않은 탐색만 다룬다.
 */
@RequiredArgsConstructor
@Component
public class RecordFacade {

    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAX_PAGE_SIZE = 50;

    private final MaterialService materialService;
    private final ExplorationService explorationService;

    /** 601 — 저장한 탐색이 1건 이상인 내 소재만, 최근 탐색일 기준 정렬 */
    public RecordInfo.MaterialPage materials(Long userId, String q, String sort, Integer page, Integer size) {
        int p = page == null || page < 0 ? 0 : page;
        int s = size == null || size < 1 ? DEFAULT_PAGE_SIZE : Math.min(size, MAX_PAGE_SIZE);
        boolean oldest = "oldest".equalsIgnoreCase(sort);
        String keyword = q == null || q.isBlank() ? null : q.trim().toLowerCase(Locale.ROOT);

        Map<Long, List<ExplorationModel>> savedByMaterial = explorationService.findSavedByUser(userId).stream()
            .collect(Collectors.groupingBy(e -> e.getMaterial().getId()));

        record Row(RecordInfo.MaterialCard card, ZonedDateTime last) {
        }
        Comparator<Row> byLast = Comparator.comparing(Row::last);
        List<RecordInfo.MaterialCard> cards = materialService.findByUser(userId).stream()
            .filter(m -> savedByMaterial.containsKey(m.getId()))
            .filter(m -> keyword == null || (m.getName() != null && m.getName().toLowerCase(Locale.ROOT).contains(keyword)))
            .map(m -> {
                List<ExplorationModel> list = savedByMaterial.get(m.getId());
                ZonedDateTime last = list.stream().map(ExplorationModel::getCreatedAt)
                    .max(Comparator.naturalOrder()).orElse(m.getCreatedAt());
                return new Row(new RecordInfo.MaterialCard(m.getId(), m.getName(), m.getMaterialTypes(),
                    list.size(), Times.iso(last)), last);
            })
            .sorted(oldest ? byLast : byLast.reversed())
            .map(Row::card)
            .toList();

        int from = Math.min(p * s, cards.size());
        int to = Math.min(from + s, cards.size());
        return new RecordInfo.MaterialPage(cards.subList(from, to), p, s, cards.size());
    }

    /** 602 — sequence 는 저장된 탐색 중 생성 순서(탐색 1, 2...), 응답은 최신순 */
    public RecordInfo.ExplorationList explorations(Long userId, Long materialId) {
        List<ExplorationModel> saved = explorationService.findSavedByUserAndMaterial(userId, materialId);
        List<RecordInfo.ExplorationItem> items = new ArrayList<>();
        for (int i = 0; i < saved.size(); i++) {
            ExplorationModel e = saved.get(i);
            items.add(new RecordInfo.ExplorationItem(e.getId(), i + 1, e.getAdditionalPrompt(),
                Times.iso(e.getCreatedAt()), Times.iso(e.getSavedAt()), e.getStatus().name()));
        }
        Collections.reverse(items);
        return new RecordInfo.ExplorationList(materialId, items);
    }

    /** 603 */
    public RecordInfo.Deleted delete(Long userId, Long explorationId) {
        ExplorationModel e = explorationService.deleteSaved(userId, explorationId);
        return new RecordInfo.Deleted(e.getId(), Times.iso(e.getDeletedAt()));
    }

    /** 604 — 전부 성공 또는 전부 거절 */
    public RecordInfo.BulkDeleted deleteAll(Long userId, List<Long> explorationIds) {
        List<Long> deleted = explorationService.deleteSavedAll(userId, explorationIds);
        return new RecordInfo.BulkDeleted(deleted.size(), deleted);
    }

    /** 605 */
    public RecordInfo.MaterialDeleted deleteMaterial(Long userId, Long materialId) {
        int count = explorationService.deleteAllOfMaterial(userId, materialId);
        return new RecordInfo.MaterialDeleted(materialId, count);
    }
}
