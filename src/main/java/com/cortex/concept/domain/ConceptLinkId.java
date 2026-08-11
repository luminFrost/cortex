package com.cortex.concept.domain;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/** {@link ConceptLink}의 복합 키. */
@Getter
@NoArgsConstructor
@EqualsAndHashCode
public class ConceptLinkId implements Serializable {

    private Long fromId;
    private Long toId;
    private LinkType type;
}
