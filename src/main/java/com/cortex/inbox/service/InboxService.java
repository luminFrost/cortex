package com.cortex.inbox.service;

import com.cortex.common.exception.NotFoundException;
import com.cortex.concept.domain.ConceptStatus;
import com.cortex.concept.dto.ConceptForm;
import com.cortex.concept.service.ConceptService;
import com.cortex.inbox.domain.InboxItem;
import com.cortex.inbox.domain.InboxStatus;
import com.cortex.inbox.dto.InboxCaptureForm;
import com.cortex.inbox.dto.InboxItemSummary;
import com.cortex.inbox.repository.InboxItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 인박스 유스케이스 (FEAT-07, FEAT-09).
 *
 * <p>FEAT-08(보강)이 붙기 전까지는 INBOX·ARCHIVED·PROMOTED만 실제로 오간다.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InboxService {

    /** Concept.title 컬럼 길이(200)와 맞춘다 — 넘으면 저장 시점에 DB 예외가 나므로 승격 전에 자른다. */
    private static final int CONCEPT_TITLE_MAX = 200;

    private final InboxItemRepository inboxItemRepository;
    private final UrlClassifier urlClassifier;
    private final ConceptService conceptService;

    /* ─────────── 조회 ─────────── */

    public List<InboxItemSummary> list(InboxStatus status) {
        InboxStatus target = (status == null) ? InboxStatus.INBOX : status;
        return inboxItemRepository.findByStatus(target, Sort.by(Sort.Direction.DESC, "createdAt")).stream()
                .map(InboxItemSummary::of)
                .toList();
    }

    public Counts counts() {
        return new Counts(
                inboxItemRepository.countByStatus(InboxStatus.INBOX),
                inboxItemRepository.countByStatus(InboxStatus.ARCHIVED)
        );
    }

    /* ─────────── 변경 ─────────── */

    @Transactional
    public Long register(InboxCaptureForm form) {
        String input = form.getInput().trim();
        InboxItem item = urlClassifier.isUrl(input)
                ? InboxItem.builder().url(input).build()
                : InboxItem.builder().rawText(input).build();
        return inboxItemRepository.save(item).getId();
    }

    @Transactional
    public void archive(Long id) {
        getEntity(id).archive();
    }

    /**
     * 인박스 항목을 정식 개념(draft)으로 전환한다 (FEAT-09).
     * 이미 승격된 항목이면 새로 만들지 않고 기존 개념 id를 그대로 돌려준다 (이중 제출 방지).
     */
    @Transactional
    public Long promote(Long id) {
        InboxItem item = getEntity(id);
        if (item.getStatus() == InboxStatus.PROMOTED) {
            return item.getPromotedConceptId();
        }

        String title = item.display();
        if (title.length() > CONCEPT_TITLE_MAX) {
            title = title.substring(0, CONCEPT_TITLE_MAX);
        }

        ConceptForm form = new ConceptForm();
        form.setTitle(title);
        form.setBodyMd("");
        form.setStatus(ConceptStatus.DRAFT);
        Long conceptId = conceptService.create(form);

        item.promote(conceptId);
        return conceptId;
    }

    @Transactional
    public void delete(Long id) {
        inboxItemRepository.delete(getEntity(id));
    }

    /* ─────────── 내부 ─────────── */

    private InboxItem getEntity(Long id) {
        return inboxItemRepository.findById(id)
                .orElseThrow(() -> NotFoundException.inboxItem(id));
    }

    public record Counts(long inbox, long archived) {
    }
}
