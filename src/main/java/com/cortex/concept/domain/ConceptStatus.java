package com.cortex.concept.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 개념 문서의 상태.
 *
 * <p>비즈니스 규칙 (DOC-02 §7)
 * <ul>
 *   <li>BR-01 — DRAFT 개념은 복습 대상에 포함되지 않는다.</li>
 *   <li>BR-02 — AI 생성물은 항상 DRAFT로만 진입한다.</li>
 * </ul>
 * 즉 검수를 거쳐 PUBLISHED가 되어야 학습이 시작된다.
 */
@Getter
@RequiredArgsConstructor
public enum ConceptStatus {

    DRAFT("초안"),
    REVIEW("검토중"),
    PUBLISHED("게시됨"),
    ARCHIVED("보관됨");

    private final String label;

    /** 복습 스케줄에 진입할 수 있는 상태인가 (BR-01). */
    public boolean isLearnable() {
        return this == PUBLISHED;
    }
}
