package com.cortex.concept.dto;

import com.cortex.concept.domain.Concept;
import com.cortex.concept.domain.ConceptStatus;

import java.time.LocalDateTime;

/**
 * 목록 카드용 요약 (SCR-04).
 * 본문 전체를 화면까지 들고 가지 않기 위해 별도 타입으로 분리한다.
 */
public record ConceptSummary(
        Long id,
        String title,
        String slug,
        String category,
        String summary,
        ConceptStatus status,
        LocalDateTime updatedAt
) {
    public static ConceptSummary of(Concept concept, String summary) {
        return new ConceptSummary(
                concept.getId(),
                concept.getTitle(),
                concept.getSlug(),
                concept.getCategory(),
                summary,
                concept.getStatus(),
                concept.getUpdatedAt()
        );
    }

    /** draft는 화면에서 흐리게 표시한다 (원칙 P5). */
    public boolean isDimmed() {
        return status == ConceptStatus.DRAFT || status == ConceptStatus.ARCHIVED;
    }
}
