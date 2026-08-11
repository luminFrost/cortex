package com.cortex.common.markdown;

import org.commonmark.Extension;
import org.commonmark.ext.gfm.tables.TablesExtension;
import org.commonmark.node.Node;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 마크다운 → HTML 렌더링 (DOC-05 FEAT-05).
 *
 * <p><b>raw HTML은 이스케이프한다.</b> 개인용 서비스지만 Phase 6에서 AI가 생성한 본문이
 * 그대로 들어오므로, 신뢰할 수 없는 입력이 화면에 삽입되는 경로를 처음부터 막아둔다.
 */
@Component
public class MarkdownRenderer {

    private static final int SUMMARY_LENGTH = 80;

    private final Parser parser;
    private final HtmlRenderer renderer;

    public MarkdownRenderer() {
        List<Extension> extensions = List.of(TablesExtension.create());
        this.parser = Parser.builder().extensions(extensions).build();
        this.renderer = HtmlRenderer.builder()
                .extensions(extensions)
                .escapeHtml(true)   // raw HTML 비허용
                .build();
    }

    public String toHtml(String markdown) {
        if (markdown == null || markdown.isBlank()) {
            return "";
        }
        Node document = parser.parse(markdown);
        return renderer.render(document);
    }

    /**
     * 목록 카드에 쓸 요약문. 마크다운 기호를 걷어내고 앞부분만 남긴다.
     * 렌더링 후 태그를 제거하는 대신 원문에서 직접 처리해 불필요한 파싱을 피한다.
     */
    public String toSummary(String markdown) {
        if (markdown == null || markdown.isBlank()) {
            return "";
        }
        String text = markdown
                .replaceAll("(?m)^#{1,6}\\s*", "")        // 제목
                .replaceAll("(?s)```.*?```", " ")          // 코드 블록
                .replaceAll("`([^`]*)`", "$1")             // 인라인 코드
                .replaceAll("!?\\[([^\\]]*)\\]\\([^)]*\\)", "$1")  // 링크·이미지
                .replaceAll("[*_>~|-]", " ")
                .replaceAll("\\s+", " ")
                .trim();

        if (text.length() <= SUMMARY_LENGTH) {
            return text;
        }
        return text.substring(0, SUMMARY_LENGTH).trim() + "…";
    }
}
