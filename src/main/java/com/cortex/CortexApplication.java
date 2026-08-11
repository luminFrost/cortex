package com.cortex;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Cortex — 개인용 CS 학습 플랫폼.
 *
 * <p>검색해서 찾은 지식을 다시 검색하지 않아도 되는 상태로 만드는 것이 목적이다.
 * 캡처 → 구조화 → 인출 연습 → 간격 반복의 순환을 시스템이 관리한다.
 *
 * <p>설계 산출물: DOC-01 시스템설계서 / DOC-02 기능명세서 / DOC-03 화면설계서
 */
@SpringBootApplication
public class CortexApplication {

    public static void main(String[] args) {
        SpringApplication.run(CortexApplication.class, args);
    }
}
