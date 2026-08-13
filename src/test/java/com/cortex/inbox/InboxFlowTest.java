package com.cortex.inbox;

import com.cortex.concept.domain.ConceptStatus;
import com.cortex.concept.repository.ConceptRepository;
import com.cortex.inbox.domain.InboxStatus;
import com.cortex.inbox.dto.InboxCaptureForm;
import com.cortex.inbox.repository.InboxItemRepository;
import com.cortex.inbox.service.InboxService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Phase 2 FEAT-07·FEAT-09 인수 시나리오 (DOC-06 §9).
 * 등록 → 목록 → 보관/승격 → 삭제가 끊김 없이 이어지는지 확인한다.
 */
@SpringBootTest
@Transactional
class InboxFlowTest {

    @Autowired
    InboxService inboxService;

    @Autowired
    InboxItemRepository inboxItemRepository;

    @Autowired
    ConceptRepository conceptRepository;

    @Test
    @DisplayName("주제 텍스트를 등록하면 rawText로 저장되고 목록 최상단에 나타난다")
    void registerText() {
        Long id = inboxService.register(capture("BM25가 TF-IDF랑 뭐가 다른지"));

        var items = inboxService.list(InboxStatus.INBOX);
        assertThat(items).extracting(i -> i.id()).contains(id);
        assertThat(items.get(0).display()).isEqualTo("BM25가 TF-IDF랑 뭐가 다른지");
    }

    @Test
    @DisplayName("URL을 등록하면 url로 분류되어 저장된다")
    void registerUrl() {
        Long id = inboxService.register(capture("https://nginx.org/en/docs/"));

        var item = inboxItemRepository.findById(id).orElseThrow();
        assertThat(item.getUrl()).isEqualTo("https://nginx.org/en/docs/");
        assertThat(item.getRawText()).isNull();
        assertThat(item.getStatus()).isEqualTo(InboxStatus.INBOX);
    }

    @Test
    @DisplayName("보관하면 미처리 목록에서 사라지고 보관함 목록에 나타난다")
    void archive() {
        Long id = inboxService.register(capture("커널 스케줄러 CFS"));

        inboxService.archive(id);

        assertThat(inboxService.list(InboxStatus.INBOX))
                .extracting(i -> i.id()).doesNotContain(id);
        assertThat(inboxService.list(InboxStatus.ARCHIVED))
                .extracting(i -> i.id()).contains(id);
        assertThat(inboxService.counts().archived()).isGreaterThanOrEqualTo(1);
    }

    @Test
    @DisplayName("삭제하면 완전히 사라진다")
    void delete() {
        Long id = inboxService.register(capture("삭제될 항목"));

        inboxService.delete(id);

        assertThat(inboxItemRepository.findById(id)).isEmpty();
    }

    @Test
    @DisplayName("검증 상한(1000자)에 가까운 긴 텍스트도 저장된다 — rawText 컬럼 길이 회귀 테스트")
    void longTextWithinValidationLimit() {
        String longText = "가".repeat(900);   // InboxCaptureForm.input 상한(1000)보다 짧지만 예전 컬럼 상한(500)은 넘는다

        Long id = inboxService.register(capture(longText));

        assertThat(inboxItemRepository.findById(id)).isPresent();
        assertThat(inboxItemRepository.findById(id).get().getRawText()).hasSize(900);
    }

    @Test
    @DisplayName("승격하면 draft 개념이 생성되고 인박스 목록에서 사라진다")
    void promote() {
        Long id = inboxService.register(capture("이벤트 기반 서버란"));

        Long conceptId = inboxService.promote(id);

        var concept = conceptRepository.findById(conceptId).orElseThrow();
        assertThat(concept.getTitle()).isEqualTo("이벤트 기반 서버란");
        assertThat(concept.getStatus()).isEqualTo(ConceptStatus.DRAFT);
        assertThat(concept.getBodyMd()).isEmpty();

        var promoted = inboxItemRepository.findById(id).orElseThrow();
        assertThat(promoted.getStatus()).isEqualTo(InboxStatus.PROMOTED);
        assertThat(promoted.getPromotedConceptId()).isEqualTo(conceptId);

        assertThat(inboxService.list(InboxStatus.INBOX)).extracting(i -> i.id()).doesNotContain(id);
        assertThat(inboxService.list(InboxStatus.ARCHIVED)).extracting(i -> i.id()).doesNotContain(id);
    }

    @Test
    @DisplayName("이미 승격된 항목을 다시 승격하면 개념이 중복 생성되지 않는다")
    void promoteTwiceIsIdempotent() {
        Long id = inboxService.register(capture("중복 승격 테스트"));

        Long firstConceptId = inboxService.promote(id);
        Long secondConceptId = inboxService.promote(id);

        assertThat(secondConceptId).isEqualTo(firstConceptId);
    }

    @Test
    @DisplayName("제목이 개념 title 컬럼 상한(200자)을 넘으면 잘려서 저장된다")
    void promoteTruncatesLongTitle() {
        // url 컬럼 상한(1000)은 넘지 않으면서 concept.title 상한(200)은 넘도록 구성
        String longUrl = "https://example.com/" + "a".repeat(250);
        Long id = inboxService.register(capture(longUrl));

        Long conceptId = inboxService.promote(id);

        assertThat(conceptRepository.findById(conceptId).orElseThrow().getTitle()).hasSize(200);
    }

    private InboxCaptureForm capture(String input) {
        InboxCaptureForm form = new InboxCaptureForm();
        form.setInput(input);
        return form;
    }
}
