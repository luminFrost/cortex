package com.cortex.inbox.domain;

import com.cortex.common.entity.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 인박스 항목 — 아직 개념으로 승격되지 않은 원시 캡처 데이터 (DOC-06 FEAT-07).
 *
 * <p>{@code rawText}와 {@code url}은 상호 배타적이다. 등록 시 입력창 하나를
 * {@link com.cortex.inbox.service.UrlClassifier}가 분류해 둘 중 하나에만 채운다 —
 * BR-05(제목 또는 URL 중 하나만 있어도 성립)를 크로스필드 검증 없이 만족시키는 설계다.
 */
@Entity
@Getter
@Table(
        name = "inbox_item",
        indexes = {
                @Index(name = "idx_inbox_status", columnList = "status")
        }
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InboxItem extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "raw_text", length = 1000)
    private String rawText;

    @Column(length = 1000)
    private String url;

    @Column(length = 1000)
    private String note;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private InboxStatus status;

    @Column(name = "promoted_concept_id")
    private Long promotedConceptId;

    @Builder
    private InboxItem(String rawText, String url, String note, InboxStatus status) {
        this.rawText = rawText;
        this.url = url;
        this.note = note;
        this.status = (status == null) ? InboxStatus.INBOX : status;
    }

    /** 목록·상세 어디서나 쓰는 표시용 값 — url이 있으면 url, 없으면 rawText. */
    public String display() {
        return url != null ? url : rawText;
    }

    public void archive() {
        this.status = InboxStatus.ARCHIVED;
    }

    /** 정식 개념으로 전환됐음을 기록한다 (FEAT-09). */
    public void promote(Long conceptId) {
        this.status = InboxStatus.PROMOTED;
        this.promotedConceptId = conceptId;
    }
}
