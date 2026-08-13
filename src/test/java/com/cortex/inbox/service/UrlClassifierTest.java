package com.cortex.inbox.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * URL 판정 규칙 검증.
 *
 * <p>DB 없이 테스트한다 — SlugGeneratorTest와 같은 이유(DOC-01 §3.1).
 */
class UrlClassifierTest {

    private final UrlClassifier classifier = new UrlClassifier();

    @Test
    @DisplayName("http·https로 시작하고 공백이 없으면 URL로 판정한다")
    void isUrl() {
        assertThat(classifier.isUrl("https://nginx.org/en/docs/")).isTrue();
        assertThat(classifier.isUrl("http://example.com")).isTrue();
        assertThat(classifier.isUrl("  https://example.com  ")).isTrue();
    }

    @Test
    @DisplayName("일반 텍스트는 URL이 아니다")
    void notUrl() {
        assertThat(classifier.isUrl("BM25가 TF-IDF랑 뭐가 다른지")).isFalse();
        assertThat(classifier.isUrl("nginx")).isFalse();
        assertThat(classifier.isUrl("ftp://example.com")).isFalse();
    }

    @Test
    @DisplayName("중간에 공백이 섞인 문자열은 URL로 보지 않는다")
    void spaceInsideBreaksUrl() {
        assertThat(classifier.isUrl("https://example.com 이거 봐줘")).isFalse();
    }

    @Test
    @DisplayName("null과 빈 문자열은 URL이 아니다")
    void nullOrBlank() {
        assertThat(classifier.isUrl(null)).isFalse();
        assertThat(classifier.isUrl("")).isFalse();
        assertThat(classifier.isUrl("   ")).isFalse();
    }
}
