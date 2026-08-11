package com.cortex.concept.controller;

import com.cortex.concept.domain.ConceptStatus;
import com.cortex.concept.dto.ConceptDetail;
import com.cortex.concept.dto.ConceptForm;
import com.cortex.concept.dto.ConceptSummary;
import com.cortex.concept.service.ConceptService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Map;

/**
 * 개념 REST API (DOC-01 §8).
 *
 * <p>Phase 1의 화면은 서버 렌더링이라 이 API가 필수는 아니다.
 * 다만 Phase 3 검색 결과 갱신과 Phase 5 그래프 화면이 JSON을 필요로 하므로
 * 계약을 미리 고정해두고, 지금은 통합 테스트의 검증 통로로 쓴다.
 */
@RestController
@RequestMapping("/api/concepts")
@RequiredArgsConstructor
public class ConceptApiController {

    private final ConceptService conceptService;

    @GetMapping
    public Map<String, Object> list(@RequestParam(required = false) String category,
                                    @RequestParam(required = false) ConceptStatus status,
                                    @RequestParam(defaultValue = "0") int page,
                                    @RequestParam(defaultValue = "20") int size) {

        Page<ConceptSummary> result = conceptService.list(category, status,
                PageRequest.of(Math.max(page, 0), size, Sort.by(Sort.Direction.DESC, "updatedAt")));

        return Map.of(
                "items", result.getContent(),
                "total", result.getTotalElements(),
                "page", result.getNumber(),
                "size", result.getSize()
        );
    }

    @GetMapping("/{id}")
    public ConceptDetail get(@PathVariable Long id) {
        return conceptService.getDetail(id);
    }

    @PostMapping
    public ResponseEntity<ConceptDetail> create(@Valid @RequestBody ConceptForm form) {
        Long id = conceptService.create(form);
        return ResponseEntity.created(URI.create("/api/concepts/" + id))
                .body(conceptService.getDetail(id));
    }

    @PatchMapping("/{id}")
    public ConceptDetail update(@PathVariable Long id, @RequestBody ConceptForm form) {
        conceptService.update(id, form);
        return conceptService.getDetail(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        conceptService.delete(id);
    }

    @GetMapping("/categories")
    public List<ConceptService.CategoryCount> categories() {
        return conceptService.categories();
    }
}
