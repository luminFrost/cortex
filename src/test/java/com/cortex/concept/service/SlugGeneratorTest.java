package com.cortex.concept.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * slug 생성 규칙 검증.
 *
 * <p>저장소 없이 테스트한다 — 도메인 로직을 DB에서 떼어놓는 원칙(DOC-01 §3.1)의 이점이
 * 실제로 드러나는 지점이다.
 */
class SlugGeneratorTest {

    private final SlugGenerator generator = new SlugGenerator(null);

    @Test
    @DisplayName("영문 제목은 소문자 하이픈 형태가 된다")
    void englishTitle() {
        assertThat(generator.generate("Reverse Proxy", s -> false)).isEqualTo("reverse-proxy");
        assertThat(generator.generate("nginx", s -> false)).isEqualTo("nginx");
    }

    @Test
    @DisplayName("한글은 그대로 유지하고 공백만 하이픈으로 바꾼다")
    void koreanTitle() {
        assertThat(generator.generate("리버스 프록시", s -> false)).isEqualTo("리버스-프록시");
    }

    @Test
    @DisplayName("특수문자는 구분자로 취급하고 양끝 하이픈은 제거한다")
    void specialCharacters() {
        assertThat(generator.generate("Apache HTTP Server!", s -> false)).isEqualTo("apache-http-server");
        assertThat(generator.generate("  ...TF-IDF...  ", s -> false)).isEqualTo("tf-idf");
    }

    @Test
    @DisplayName("중복이면 숫자 접미사를 붙인다")
    void duplicated() {
        Set<String> existing = Set.of("nginx", "nginx-2");
        assertThat(generator.generate("nginx", existing::contains)).isEqualTo("nginx-3");
    }

    @Test
    @DisplayName("제목이 기호뿐이면 기본값으로 대체한다")
    void blankAfterSlugify() {
        assertThat(generator.generate("!!!", s -> false)).isEqualTo("concept");
    }
}
