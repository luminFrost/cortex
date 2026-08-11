package com.cortex.concept;

import com.cortex.concept.domain.ConceptStatus;
import com.cortex.concept.dto.ConceptForm;
import com.cortex.concept.repository.ConceptRepository;
import com.cortex.concept.service.ConceptService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Phase 1 인수 시나리오 (DOC-05 §9 그림 9-1).
 * 작성 → 조회 → 수정 → 필터 → 삭제가 끊김 없이 이어지는지 확인한다.
 */
@SpringBootTest
@Transactional
class ConceptFlowTest {

    @Autowired
    ConceptService conceptService;

    @Autowired
    ConceptRepository conceptRepository;

    @Test
    @DisplayName("개념을 만들고 조회·수정·삭제하는 전체 흐름이 동작한다")
    void fullFlow() {
        // 작성
        ConceptForm form = new ConceptForm();
        form.setTitle("이벤트 루프");
        form.setCategory("운영체제");
        form.setBodyMd("## 개요\n\n단일 스레드에서 이벤트를 순차 처리한다.");
        form.setStatus(ConceptStatus.DRAFT);

        Long id = conceptService.create(form);
        assertThat(id).isNotNull();

        // 조회 — 마크다운이 렌더링되고 목차가 추출된다
        var detail = conceptService.getDetail(id);
        assertThat(detail.title()).isEqualTo("이벤트 루프");
        assertThat(detail.slug()).isEqualTo("이벤트-루프");
        assertThat(detail.bodyHtml()).contains("<h2>개요</h2>");
        assertThat(detail.headings()).containsExactly("개요");

        // 수정 — 상태를 게시됨으로 올린다
        ConceptForm edit = new ConceptForm();
        edit.setTitle("이벤트 루프");
        edit.setCategory("운영체제");
        edit.setBodyMd("## 개요\n\n수정된 본문\n\n## 동작 방식\n\n큐에서 콜백을 꺼낸다.");
        edit.setStatus(ConceptStatus.PUBLISHED);
        conceptService.update(id, edit);

        var updated = conceptService.getDetail(id);
        assertThat(updated.status()).isEqualTo(ConceptStatus.PUBLISHED);
        assertThat(updated.headings()).containsExactly("개요", "동작 방식");
        assertThat(updated.slug()).isEqualTo("이벤트-루프");  // slug는 유지된다

        // 필터 — 카테고리로 조회된다
        var page = conceptService.list("운영체제", null, PageRequest.of(0, 20));
        assertThat(page.getContent())
                .extracting(c -> c.title())
                .contains("이벤트 루프");

        // 삭제
        conceptService.delete(id);
        assertThat(conceptRepository.findById(id)).isEmpty();
    }

    @Test
    @DisplayName("같은 제목으로 두 번 만들면 slug가 구분된다")
    void duplicatedTitle() {
        ConceptForm first = new ConceptForm();
        first.setTitle("중복 제목 테스트");
        Long firstId = conceptService.create(first);

        ConceptForm second = new ConceptForm();
        second.setTitle("중복 제목 테스트");
        Long secondId = conceptService.create(second);

        assertThat(conceptService.getDetail(firstId).slug()).isEqualTo("중복-제목-테스트");
        assertThat(conceptService.getDetail(secondId).slug()).isEqualTo("중복-제목-테스트-2");
    }

    @Test
    @DisplayName("없는 개념을 조회하면 예외가 발생한다")
    void notFound() {
        assertThatThrownBy(() -> conceptService.getDetail(999_999L))
                .hasMessageContaining("개념을 찾을 수 없습니다");
    }

    @Test
    @DisplayName("카테고리를 비우면 미분류로 저장된다")
    void defaultCategory() {
        ConceptForm form = new ConceptForm();
        form.setTitle("카테고리 없는 개념");
        form.setCategory("  ");

        Long id = conceptService.create(form);
        assertThat(conceptService.getDetail(id).category()).isEqualTo("미분류");
    }

    @Test
    @DisplayName("시드 데이터가 기동 시 생성되어 있다")
    void seeded() {
        assertThat(conceptRepository.count()).isGreaterThanOrEqualTo(5);
        assertThat(conceptRepository.findBySlug("nginx")).isPresent();
    }
}
