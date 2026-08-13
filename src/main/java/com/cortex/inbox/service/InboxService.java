package com.cortex.inbox.service;

import com.cortex.common.exception.NotFoundException;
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
 * 인박스 유스케이스 (FEAT-07).
 *
 * <p>FEAT-08(보강)·FEAT-09(승격)이 붙기 전까지는 INBOX와 ARCHIVED만 실제로 오간다.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InboxService {

    private final InboxItemRepository inboxItemRepository;
    private final UrlClassifier urlClassifier;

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
