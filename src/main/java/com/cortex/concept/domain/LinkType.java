package com.cortex.concept.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 개념 간 관계 유형.
 *
 * <p>PREREQUISITE 관계만 방향성 그래프로 취급하여 위상정렬 학습경로 계산에 사용한다 (Phase 5).
 * 이 관계는 반드시 비순환(DAG)이어야 하며, 등록 시점에 순환 검사를 수행한다.
 */
@Getter
@RequiredArgsConstructor
public enum LinkType {

    PREREQUISITE("선수"),
    RELATED("연관");

    private final String label;
}
