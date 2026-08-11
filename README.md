# Cortex

> 검색해서 찾은 지식을 **다시 검색하지 않아도 되는 상태**로 만드는 개인용 CS 학습 플랫폼.

궁금한 걸 인박스에 던져두면 시스템이 개념 문서 · 실습 · 자료 · 퀴즈로 키워주고,
망각곡선에 맞춰 다시 꺼내준다.

## 실행

```bash
./gradlew bootRun          # http://localhost:8080
./gradlew test             # 테스트
```

H2 콘솔은 <http://localhost:8080/h2-console> (JDBC URL `jdbc:h2:file:./data/cortex`, 사용자 `sa`).

## 기술 스택

| 항목 | 값 |
|------|-----|
| Java | 21 (LTS) |
| Spring Boot | 4.1.0 |
| 빌드 | Gradle 9.5.1 (Groovy DSL) |
| ORM | Spring Data JPA / Hibernate |
| View | Thymeleaf 서버 렌더링 |
| DB | H2 (파일 모드) |
| 마크다운 | commonmark-java |

## 패키지 구조

기능별(package-by-feature). 각 기능 패키지 안에 domain / repository / service / controller를 둔다.

```
com.cortex
├── common/
│   ├── config/      JpaConfig (JPA Auditing)
│   ├── entity/      BaseTimeEntity
│   ├── exception/   NotFoundException
│   ├── init/        DataSeeder (초기 시드)
│   ├── markdown/    MarkdownRenderer
│   └── web/         HomeController, GlobalExceptionHandler
└── concept/         개념 — 이 시스템의 중심 엔티티
    ├── domain/      Concept, ConceptStatus, ConceptLink, LinkType
    ├── repository/  ConceptRepository, ConceptLinkRepository
    ├── service/     ConceptService, SlugGenerator
    ├── dto/         ConceptForm, ConceptSummary, ConceptDetail
    └── controller/  ConceptController(화면), ConceptApiController(REST)
```

## 개발 원칙

**직접 구현할 것** — 이 프로젝트는 실사용 제품이자 CS 학습 수단이다.
아래는 라이브러리로 대체하지 않는다.

| 영역 | 직접 구현 | 쓰지 않을 것 |
|------|-----------|--------------|
| 검색 | 토크나이저 · 역색인 · BM25 | H2 전문검색, Elasticsearch |
| 복습 | SM-2 간격반복 | Anki 연동 |
| 학습경로 | DAG 위상정렬 | 그래프 라이브러리의 정렬 기능 |

**계층 경계** — 도메인 로직은 DB·HTTP를 몰라야 한다.
BM25 점수 계산이나 SM-2 간격 계산은 DB 없이 값만 넣어 검증할 수 있어야 한다.

**상태 규칙** — `DRAFT` 개념은 복습 대상에 들어가지 않는다.
AI가 생성한 본문도 항상 `DRAFT`로만 진입하며, 사람이 검수해야 학습이 시작된다.

## 진행 상황

| Phase | 내용 | 상태 |
|-------|------|------|
| 1 | 기반 구축 — 개념 CRUD, 목록·상세·편집 | 진행 중 |
| 2 | 캡처 확보 — 학습 인박스, 메타 자동수집 | 예정 |
| 3 | **검색 완성** — 역색인, BM25 (1차 릴리스) | 예정 |
| 4 | 학습 루프 — 퀴즈, SM-2 복습, 일일 배치 | 예정 |
| 5 | **지식 그래프** — 위상정렬 학습경로 | 예정 |
| 6 | 확장 — 실습, AI 생성, 자동 수집 | 예정 |

설계 산출물은 별도 문서 세트(DOC-00 ~ DOC-05)로 관리한다.
