package com.cortex.inbox.dto;

import com.cortex.inbox.domain.InboxItem;
import com.cortex.inbox.domain.InboxStatus;

import java.time.LocalDateTime;

/** 인박스 목록 항목용 (SCR-02). */
public record InboxItemSummary(
        Long id,
        String display,
        InboxStatus status,
        LocalDateTime createdAt
) {
    public static InboxItemSummary of(InboxItem item) {
        return new InboxItemSummary(item.getId(), item.display(), item.getStatus(), item.getCreatedAt());
    }
}
