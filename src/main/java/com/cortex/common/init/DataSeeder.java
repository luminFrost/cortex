package com.cortex.common.init;

import com.cortex.concept.domain.Concept;
import com.cortex.concept.domain.ConceptStatus;
import com.cortex.concept.repository.ConceptRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.ApplicationArguments;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 초기 시드 데이터.
 *
 * <p>화면을 개발하는 동안 빈 목록만 보면 진행이 어렵다.
 * 첫 콘텐츠는 이 프로젝트를 만들며 실제로 다룬 개념들로 채운다 —
 * <b>개발이 곧 콘텐츠 생산</b>이라는 완주 전략 5의 첫 적용이다.
 *
 * <p>이미 데이터가 있으면 아무것도 하지 않으므로 재기동해도 안전하다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements ApplicationRunner {

    private final ConceptRepository conceptRepository;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (conceptRepository.count() > 0) {
            return;
        }
        conceptRepository.saveAll(seeds());
        log.info("시드 개념 {}건 생성", conceptRepository.count());
    }

    private List<Concept> seeds() {
        return List.of(
                Concept.builder()
                        .title("nginx").slug("nginx").category("네트워크")
                        .status(ConceptStatus.PUBLISHED)
                        .bodyMd("""
                                이벤트 기반 아키텍처를 사용하는 웹 서버. 적은 자원으로 많은 동시 접속을 처리한다.

                                ## 핵심 특징

                                - **이벤트 기반 비동기** — 소수의 워커 프로세스가 다중 연결을 처리
                                - 정적 파일 서빙이 빠름
                                - 리버스 프록시 · 로드 밸런서 · 캐시 서버로도 사용

                                ## Apache와의 차이

                                | 항목 | nginx | Apache |
                                |------|-------|--------|
                                | 처리 방식 | 이벤트 기반 | 프로세스/스레드 |
                                | 동시 접속 | 강함 | 무거워질 수 있음 |
                                | 동적 처리 | 외부로 프록시 | 모듈 내장 |

                                ## 왜 메모리를 적게 쓰는가

                                Apache의 prefork MPM은 연결마다 프로세스를 할당한다.
                                nginx는 이벤트 루프로 한 워커가 수천 개 연결을 돌아가며 처리하므로
                                연결 수가 늘어도 메모리가 선형으로 증가하지 않는다.
                                """)
                        .build(),

                Concept.builder()
                        .title("Apache HTTP Server").slug("apache-http-server").category("네트워크")
                        .status(ConceptStatus.PUBLISHED)
                        .bodyMd("""
                                1995년에 등장한 웹 서버. 오랜 기간 사실상의 표준이었다.

                                ## 처리 모델 (MPM)

                                - `prefork` — 연결당 프로세스. 안정적이지만 메모리 소비가 큼
                                - `worker` — 프로세스 + 스레드 혼합
                                - `event` — nginx와 유사한 이벤트 방식

                                ## 강점

                                `.htaccess`를 통한 디렉터리 단위 설정과 풍부한 모듈 생태계.
                                동적 처리 모듈을 내장해 PHP 등을 자체 처리할 수 있다.
                                """)
                        .build(),

                Concept.builder()
                        .title("리버스 프록시").slug("리버스-프록시").category("네트워크")
                        .status(ConceptStatus.PUBLISHED)
                        .bodyMd("""
                                클라이언트 요청을 대신 받아 뒤쪽 서버로 전달하는 중계 서버.

                                ## 포워드 프록시와의 차이

                                포워드 프록시는 **클라이언트**를 감추고,
                                리버스 프록시는 **서버**를 감춘다.

                                ## 쓰는 이유

                                - 부하 분산
                                - SSL 종료 처리
                                - 캐싱
                                - 내부 서버 구조 은닉
                                """)
                        .build(),

                Concept.builder()
                        .title("역색인").slug("역색인").category("자료구조")
                        .status(ConceptStatus.DRAFT)
                        .bodyMd("""
                                단어에서 문서로의 매핑. 검색 엔진의 핵심 자료구조다.

                                ## 구조

                                ```
                                "이벤트" → [문서1, 문서5, 문서9]
                                "서버"   → [문서1, 문서2, 문서5]
                                ```

                                문서에서 단어를 찾는 게 아니라 **단어에서 문서를 찾는다**.
                                그래서 "역(inverted)" 색인이다.

                                ## Phase 3에서 직접 구현 예정
                                """)
                        .build(),

                Concept.builder()
                        .title("TF-IDF").slug("tf-idf").category("자료구조")
                        .status(ConceptStatus.DRAFT)
                        .bodyMd("""
                                단어 빈도(TF)와 역문서빈도(IDF)를 곱해 단어의 중요도를 계산한다.

                                ## 직관

                                - 문서에 자주 나오는 단어일수록 중요하다 (TF)
                                - 단 모든 문서에 나오는 단어는 안 중요하다 (IDF)

                                "그리고", "하지만" 같은 단어가 걸러지는 이유다.

                                ## 한계

                                문서 길이를 고려하지 않는다. 긴 문서가 무조건 유리해진다.
                                이를 보정한 것이 BM25.
                                """)
                        .build()
        );
    }
}
