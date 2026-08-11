package com.cortex.concept.service;

import com.cortex.concept.repository.ConceptRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.text.Normalizer;
import java.util.Locale;
import java.util.function.Predicate;

/**
 * 제목에서 slug를 만든다 (DOC-05 FEAT-02).
 *
 * <pre>
 *   nginx           → nginx
 *   Reverse Proxy   → reverse-proxy
 *   리버스 프록시     → 리버스-프록시     (한글은 유지, URL 인코딩으로 처리)
 *   nginx (중복)     → nginx-2
 * </pre>
 *
 * <p>한글을 로마자로 변환하지 않는 이유: 변환 규칙이 모호해 되레 읽기 어려워지고,
 * 브라우저가 한글 URL을 자동 인코딩해 실사용에 문제가 없기 때문이다.
 */
@Component
@RequiredArgsConstructor
public class SlugGenerator {

    private static final int MAX_LENGTH = 200;

    private final ConceptRepository conceptRepository;

    /** 저장소를 조회해 중복되지 않는 slug를 만든다. */
    public String generate(String title) {
        return generate(title, conceptRepository::existsBySlug);
    }

    /**
     * 중복 판정을 주입받는 형태. 저장소 없이 단위 테스트할 수 있도록 분리했다.
     * 도메인 로직을 DB에서 떼어놓는다는 원칙(DOC-01 §3.1)의 작은 적용 사례다.
     */
    public String generate(String title, Predicate<String> exists) {
        String base = slugify(title);
        if (base.isBlank()) {
            base = "concept";
        }
        if (!exists.test(base)) {
            return base;
        }
        for (int suffix = 2; ; suffix++) {
            String candidate = base + "-" + suffix;
            if (!exists.test(candidate)) {
                return candidate;
            }
        }
    }

    private String slugify(String raw) {
        if (raw == null) {
            return "";
        }
        String s = Normalizer.normalize(raw.trim(), Normalizer.Form.NFC)
                .toLowerCase(Locale.ROOT);

        // 한글·영문·숫자만 남기고 나머지는 구분자로 취급
        s = s.replaceAll("[^\\p{IsHangul}a-z0-9]+", "-");
        s = s.replaceAll("^-+|-+$", "");

        if (s.length() > MAX_LENGTH) {
            s = s.substring(0, MAX_LENGTH).replaceAll("-+$", "");
        }
        return s;
    }
}
