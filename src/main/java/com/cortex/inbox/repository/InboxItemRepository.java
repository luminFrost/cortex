package com.cortex.inbox.repository;

import com.cortex.inbox.domain.InboxItem;
import com.cortex.inbox.domain.InboxStatus;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InboxItemRepository extends JpaRepository<InboxItem, Long> {

    List<InboxItem> findByStatus(InboxStatus status, Sort sort);

    long countByStatus(InboxStatus status);
}
