package com.cortex.inbox.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/** 인박스 퀵 캡처 폼 (SCR-02). 주제 텍스트 또는 URL을 한 칸에 받는다. */
@Getter
@Setter
public class InboxCaptureForm {

    @NotBlank(message = "내용을 입력해 주세요.")
    @Size(max = 1000, message = "1000자를 넘을 수 없습니다.")
    private String input;
}
