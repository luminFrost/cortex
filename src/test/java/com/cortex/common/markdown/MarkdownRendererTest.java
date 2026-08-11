package com.cortex.common.markdown;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MarkdownRendererTest {

    private final MarkdownRenderer renderer = new MarkdownRenderer();

    @Test
    @DisplayName("제목과 목록을 HTML로 변환한다")
    void basicRendering() {
        String html = renderer.toHtml("""
                ## 제목

                - 첫째
                - 둘째
                """);

        assertThat(html).contains("<h2>제목</h2>");
        assertThat(html).contains("<li>첫째</li>");
    }

    @Test
    @DisplayName("표 확장이 동작한다")
    void tableExtension() {
        String html = renderer.toHtml("""
                | 항목 | 값 |
                |------|-----|
                | A    | 1   |
                """);

        assertThat(html).contains("<table>");
        assertThat(html).contains("<td>A</td>");
    }

    @Test
    @DisplayName("raw HTML은 이스케이프되어 실행되지 않는다")
    void rawHtmlIsEscaped() {
        String html = renderer.toHtml("<script>alert('xss')</script>");

        assertThat(html).doesNotContain("<script>");
        assertThat(html).contains("&lt;script&gt;");
    }

    @Test
    @DisplayName("요약은 마크다운 기호를 제거하고 길이를 제한한다")
    void summary() {
        String summary = renderer.toSummary("""
                ## 제목

                **굵은** 텍스트와 `코드`가 섞인 본문입니다.
                """);

        assertThat(summary).doesNotContain("#", "*", "`");
        assertThat(summary).contains("굵은 텍스트와 코드가 섞인 본문입니다.");
    }

    @Test
    @DisplayName("80자를 넘으면 말줄임한다")
    void summaryTruncation() {
        String summary = renderer.toSummary("가".repeat(200));

        assertThat(summary).hasSize(81);
        assertThat(summary).endsWith("…");
    }

    @Test
    @DisplayName("빈 본문은 빈 문자열을 돌려준다")
    void blankBody() {
        assertThat(renderer.toHtml(null)).isEmpty();
        assertThat(renderer.toSummary("  ")).isEmpty();
    }
}
