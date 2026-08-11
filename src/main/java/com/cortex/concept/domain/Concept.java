package com.cortex.concept.domain;

import com.cortex.common.entity.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 개념 — 이 시스템의 중심 엔티티.
 *
 * <p>모듈을 병렬로 나열하지 않고 개념 하나를 중심으로 방사형으로 붙인다 (DOC-01 §2.1).
 * 본문·자료·실습·퀴즈·복습상태·관계가 모두 이 엔티티에 연결된다.
 *
 * <p>Phase 1에서는 본문(bodyMd)까지만 다루고, 나머지 연관은 해당 Phase에서 추가한다.
 */
@Entity
@Getter
@Table(
        name = "concept",
        indexes = {
                @Index(name = "idx_concept_category", columnList = "category"),
                @Index(name = "idx_concept_status", columnList = "status")
        }
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Concept extends BaseTimeEntity {

    public static final String UNCATEGORIZED = "미분류";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    /** URL 및 사람이 읽는 식별자. 제목에서 생성하며 전역 유일하다. */
    @Column(nullable = false, unique = true, length = 220)
    private String slug;

    @Column(nullable = false, length = 60)
    private String category;

    /** 마크다운 원문. 렌더링은 조회 시점에 수행한다. */
    @Lob
    @Column(name = "body_md", nullable = false)
    private String bodyMd;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ConceptStatus status;

    @Builder
    private Concept(String title, String slug, String category, String bodyMd, ConceptStatus status) {
        this.title = title;
        this.slug = slug;
        this.category = (category == null || category.isBlank()) ? UNCATEGORIZED : category.trim();
        this.bodyMd = (bodyMd == null) ? "" : bodyMd;
        this.status = (status == null) ? ConceptStatus.DRAFT : status;
    }

    /**
     * 내용 수정. slug는 한 번 정해지면 바뀌지 않는다.
     * 외부 링크와 북마크가 깨지는 비용이 제목 변경의 이득보다 크기 때문이다.
     */
    public void update(String title, String category, String bodyMd, ConceptStatus status) {
        if (title != null && !title.isBlank()) {
            this.title = title.trim();
        }
        if (category != null && !category.isBlank()) {
            this.category = category.trim();
        }
        if (bodyMd != null) {
            this.bodyMd = bodyMd;
        }
        if (status != null) {
            this.status = status;
        }
    }

    /** 검수를 마치고 학습 대상으로 확정한다 (BR-01). */
    public void publish() {
        this.status = ConceptStatus.PUBLISHED;
    }

    public boolean isLearnable() {
        return status.isLearnable();
    }
}
