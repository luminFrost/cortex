package com.cortex.concept.dto;

import com.cortex.concept.domain.Concept;
import com.cortex.concept.domain.ConceptStatus;

import java.time.LocalDateTime;
import java.util.List;

/** 상세 화면용 (SCR-05). 렌더링된 본문과 목차를 함께 담는다. */
public record ConceptDetail(
        Long id,
        String title,
        String slug,
        String category,
        String bodyHtml,
        List<String> headings,
        ConceptStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static ConceptDetail of(Concept concept, String bodyHtml, List<String> headings) {
        return new ConceptDetail(
                concept.getId(),
                concept.getTitle(),
                concept.getSlug(),
                concept.getCategory(),
                bodyHtml,
                headings,
                concept.getStatus(),
                concept.getCreatedAt(),
                concept.getUpdatedAt()
        );
    }

    public boolean hasBody() {
        return bodyHtml != null && !bodyHtml.isBlank();
    }
}
