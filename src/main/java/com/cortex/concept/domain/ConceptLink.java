package com.cortex.concept.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 개념 간 관계. Phase 5 학습 지도에서 본격적으로 사용한다.
 *
 * <p>Phase 1에서는 스키마만 준비하고 화면은 제공하지 않는다.
 * 미리 만들지 않는 이유는 SR-04(설계 변경 재작업) 회피이지만,
 * 테이블 자체는 개념 삭제 시 CASCADE 동작을 처음부터 검증해두는 편이 낫다 (BR-06).
 */
@Entity
@Getter
@Table(name = "concept_link")
@IdClass(ConceptLinkId.class)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ConceptLink {

    @Id
    @Column(name = "from_id")
    private Long fromId;

    @Id
    @Column(name = "to_id")
    private Long toId;

    @Id
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private LinkType type;

    @Builder
    private ConceptLink(Long fromId, Long toId, LinkType type) {
        this.fromId = fromId;
        this.toId = toId;
        this.type = type;
    }
}
