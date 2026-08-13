package com.cortex.inbox.domain;

/**
 * 인박스 항목의 상태 (MASTER DOC §5.1).
 *
 * <p>FEAT-07(등록)에서는 INBOX·ARCHIVED만 실제로 발생한다. ENRICHING·TRIAGED는
 * FEAT-08(URL 메타 자동수집), PROMOTED는 FEAT-09(개념 승격)에서 쓰인다.
 */
public enum InboxStatus {
    INBOX,
    ENRICHING,
    TRIAGED,
    PROMOTED,
    ARCHIVED
}
