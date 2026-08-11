package com.cortex.concept.dto;

import com.cortex.concept.domain.Concept;
import com.cortex.concept.domain.ConceptStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** 개념 작성·수정 폼 (SCR-06). */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ConceptForm {

    @NotBlank(message = "제목을 입력해 주세요.")
    @Size(max = 200, message = "제목은 200자를 넘을 수 없습니다.")
    private String title;

    @Size(max = 60, message = "카테고리는 60자를 넘을 수 없습니다.")
    private String category;

    private String bodyMd;

    private ConceptStatus status = ConceptStatus.DRAFT;

    public static ConceptForm from(Concept concept) {
        return new ConceptForm(
                concept.getTitle(),
                concept.getCategory(),
                concept.getBodyMd(),
                concept.getStatus()
        );
    }
}
