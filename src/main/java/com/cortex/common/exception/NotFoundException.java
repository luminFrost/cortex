package com.cortex.common.exception;

/** 조회 대상이 없을 때. 전역 핸들러가 404 화면 또는 JSON으로 변환한다. */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }

    public static NotFoundException concept(Long id) {
        return new NotFoundException("개념을 찾을 수 없습니다. id=" + id);
    }

    public static NotFoundException inboxItem(Long id) {
        return new NotFoundException("인박스 항목을 찾을 수 없습니다. id=" + id);
    }
}
