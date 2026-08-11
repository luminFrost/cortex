package com.cortex.concept.service;

import com.cortex.common.exception.NotFoundException;
import com.cortex.common.markdown.MarkdownRenderer;
import com.cortex.concept.domain.Concept;
import com.cortex.concept.domain.ConceptStatus;
import com.cortex.concept.dto.ConceptDetail;
import com.cortex.concept.dto.ConceptForm;
import com.cortex.concept.dto.ConceptSummary;
import com.cortex.concept.repository.ConceptLinkRepository;
import com.cortex.concept.repository.ConceptRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 개념 유스케이스 (FEAT-02).
 *
 * <p>여러 저장소와 렌더러를 묶어 하나의 유스케이스를 완성하고 트랜잭션 경계를 잡는다.
 * HTTP 관심사는 컨트롤러에, SQL은 저장소에 두고 여기서는 다루지 않는다 (DOC-01 §3.1).
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ConceptService {

    private static final Pattern H2_PATTERN = Pattern.compile("(?m)^##\\s+(.+)$");

    private final ConceptRepository conceptRepository;
    private final ConceptLinkRepository conceptLinkRepository;
    private final SlugGenerator slugGenerator;
    private final MarkdownRenderer markdownRenderer;

    /* ─────────── 조회 ─────────── */

    public Page<ConceptSummary> list(String category, ConceptStatus status, Pageable pageable) {
        Page<Concept> page = findPage(category, status, pageable);
        return page.map(c -> ConceptSummary.of(c, markdownRenderer.toSummary(c.getBodyMd())));
    }

    private Page<Concept> findPage(String category, ConceptStatus status, Pageable pageable) {
        boolean hasCategory = category != null && !category.isBlank();
        if (hasCategory && status != null) {
            return conceptRepository.findByCategoryAndStatus(category, status, pageable);
        }
        if (hasCategory) {
            return conceptRepository.findByCategory(category, pageable);
        }
        if (status != null) {
            return conceptRepository.findByStatus(status, pageable);
        }
        return conceptRepository.findAll(pageable);
    }

    public ConceptDetail getDetail(Long id) {
        Concept concept = getEntity(id);
        String html = markdownRenderer.toHtml(concept.getBodyMd());
        return ConceptDetail.of(concept, html, extractHeadings(concept.getBodyMd()));
    }

    public Concept getEntity(Long id) {
        return conceptRepository.findById(id)
                .orElseThrow(() -> NotFoundException.concept(id));
    }

    public ConceptForm getForm(Long id) {
        return ConceptForm.from(getEntity(id));
    }

    public List<CategoryCount> categories() {
        return conceptRepository.findDistinctCategories().stream()
                .map(name -> new CategoryCount(name, conceptRepository.countByCategory(name)))
                .toList();
    }

    /* ─────────── 변경 ─────────── */

    @Transactional
    public Long create(ConceptForm form) {
        Concept concept = Concept.builder()
                .title(form.getTitle().trim())
                .slug(slugGenerator.generate(form.getTitle()))
                .category(form.getCategory())
                .bodyMd(form.getBodyMd())
                .status(form.getStatus())
                .build();
        return conceptRepository.save(concept).getId();
    }

    @Transactional
    public void update(Long id, ConceptForm form) {
        Concept concept = getEntity(id);
        concept.update(form.getTitle(), form.getCategory(), form.getBodyMd(), form.getStatus());
    }

    /** 연결된 관계까지 함께 제거한다 (BR-06 고아 데이터 방지). */
    @Transactional
    public void delete(Long id) {
        Concept concept = getEntity(id);
        conceptLinkRepository.deleteAllByConceptId(id);
        conceptRepository.delete(concept);
    }

    /* ─────────── 내부 ─────────── */

    /** 본문의 h2를 뽑아 상세 화면 목차로 쓴다. */
    private List<String> extractHeadings(String markdown) {
        List<String> headings = new ArrayList<>();
        if (markdown == null || markdown.isBlank()) {
            return headings;
        }
        Matcher matcher = H2_PATTERN.matcher(markdown);
        while (matcher.find()) {
            headings.add(matcher.group(1).trim());
        }
        return headings;
    }

    public record CategoryCount(String name, long count) {
    }
}
