package com.cortex.concept.repository;

import com.cortex.concept.domain.Concept;
import com.cortex.concept.domain.ConceptStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ConceptRepository extends JpaRepository<Concept, Long> {

    Optional<Concept> findBySlug(String slug);

    boolean existsBySlug(String slug);

    Page<Concept> findByCategory(String category, Pageable pageable);

    Page<Concept> findByStatus(ConceptStatus status, Pageable pageable);

    Page<Concept> findByCategoryAndStatus(String category, ConceptStatus status, Pageable pageable);

    /** 좌측 내비 카테고리 트리용. 개념이 하나라도 있는 카테고리만 노출한다. */
    @Query("select distinct c.category from Concept c order by c.category")
    List<String> findDistinctCategories();

    long countByCategory(String category);
}
