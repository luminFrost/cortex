package com.cortex.inbox.service;

import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

/**
 * 인박스 퀵 입력창의 값이 URL인지 주제 텍스트인지 판정한다 (DOC-06 §2.3).
 *
 * <p>입력창을 하나만 두고 서버에서 분류하는 편이, 별도 URL 필드를 만들고
 * "둘 중 하나는 있어야 한다"를 검증하는 것보다 간단하다 — DB 없이 순수 함수로
 * 테스트할 수 있다는 것도 이점이다 (DOC-01 §3.1 원칙).
 */
@Component
public class UrlClassifier {

    private static final Pattern URL_PATTERN = Pattern.compile("^https?://\\S+$", Pattern.CASE_INSENSITIVE);

    public boolean isUrl(String input) {
        return input != null && URL_PATTERN.matcher(input.trim()).matches();
    }
}
