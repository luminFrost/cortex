package com.cortex.concept.repository;

import com.cortex.concept.domain.ConceptLink;
import com.cortex.concept.domain.ConceptLinkId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ConceptLinkRepository extends JpaRepository<ConceptLink, ConceptLinkId> {

    List<ConceptLink> findByFromId(Long fromId);

    List<ConceptLink> findByToId(Long toId);

    /** 개념 삭제 시 고아 관계 제거 (BR-06). */
    @Modifying
    @Query("delete from ConceptLink l where l.fromId = :conceptId or l.toId = :conceptId")
    void deleteAllByConceptId(Long conceptId);
}
