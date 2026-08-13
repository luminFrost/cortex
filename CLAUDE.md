# Cortex

> 이 파일은 Claude(Claude Code / Cowork / 데스크탑)가 **매 세션 시작 시 자동으로 읽는 프로젝트 메모리**다.
> 세션이 끊기거나 도구를 바꿔도 여기 적힌 내용으로 맥락을 이어간다.
> 작업 상태가 바뀌면 아래 **"작업 상태 / 다음 단계"**를 갱신하고 커밋한다.

---

## 프로젝트 개요

**검색해서 찾은 지식을 다시 검색하지 않아도 되는 상태로 만드는 개인용 CS 학습 플랫폼.**

궁금한 걸 인박스에 던져두면 시스템이 개념 문서 · 실습 · 자료 · 퀴즈로 키워주고,
망각곡선에 맞춰 다시 꺼내준다. 단일 사용자용이며 계정·권한·협업 기능은 범위 밖이다.

이 프로젝트는 **실사용 제품이자 CS 학습 수단**이다. 그래서 검색엔진·간격반복·그래프
알고리즘은 라이브러리로 대체하지 않고 직접 구현한다. 구현하며 배운 내용은 다시
이 서비스에 개념 문서로 등록한다 — **개발이 곧 콘텐츠 생산**이 되는 구조다.

### 세 가지 핵심 루프

| 루프 | 흐름 | 목적 |
|---|---|---|
| 캡처 | 궁금증 → 인박스 → 개념 승격 | 놓치지 않기 |
| 학습 | 오늘의 학습 → 읽기 → 실습 → 퀴즈 | 익히기 |
| 정착 | 복습 스케줄 → 재등장 → 약점 보강 | 안 잊기 |

### 설계 철학 — 모든 것은 "개념"에 매달린다

모듈을 병렬로 나열하지 않는다. **개념(Concept) 하나를 중심으로 방사형**으로 붙인다.
개념 하나에 본문 · 자료 · 실습 · 퀴즈 · 복습상태 · 연결개념이 모두 연결된다.
그래야 검색 → 학습 → 실습 → 퀴즈 → 복습이 하나의 흐름으로 이어진다.

---

## 기술 스택

| 항목 | 버전 |
|------|------|
| Java | 21 (LTS, Temurin) |
| Spring Boot | 4.1.0 |
| 빌드 | Gradle 9.5.1 (Groovy DSL, wrapper 포함) |
| ORM | Spring Data JPA / Hibernate |
| View | Thymeleaf 서버 렌더링 |
| DB | H2 파일 모드 (`./data/cortex`) |
| 마크다운 | commonmark-java 0.22.0 (+ gfm-tables) |
| 기타 | Lombok, Bean Validation |

> 2026-08-11에 Python + FastAPI + React → Java + Spring Boot + Thymeleaf로 스택을 변경했고(AD-01),
> 2026-08-12에 DOC-01/04/05를 이 스택 기준으로 개정했다. 설계 산출물은 모두 최신 상태다.

---

## 아키텍처 / 패키지 구조

기능별(package-by-feature). 각 기능 패키지 안에 domain / repository / service / dto / controller를 둔다.

```
com.cortex
├── common/
│   ├── config/      JpaConfig (JPA Auditing)
│   ├── entity/      BaseTimeEntity (생성·수정 시각)
│   ├── exception/   NotFoundException
│   ├── init/        DataSeeder (초기 시드 5건)
│   ├── markdown/    MarkdownRenderer (commonmark, raw HTML 이스케이프)
│   └── web/         HomeController, GlobalExceptionHandler
├── concept/         개념 — 이 시스템의 중심 엔티티
│   ├── domain/      Concept, ConceptStatus, ConceptLink, LinkType, ConceptLinkId
│   ├── repository/  ConceptRepository, ConceptLinkRepository
│   ├── service/     ConceptService, SlugGenerator
│   ├── dto/         ConceptForm, ConceptSummary, ConceptDetail
│   └── controller/  ConceptController(화면), ConceptApiController(REST)
└── inbox/           인박스 — Phase 2, FEAT-07
    ├── domain/      InboxItem, InboxStatus
    ├── repository/  InboxItemRepository
    ├── service/     InboxService, UrlClassifier
    ├── dto/         InboxCaptureForm, InboxItemSummary
    └── controller/  InboxController
```

`engines/` 패키지는 Phase 3부터 생긴다 — 검색 · 복습 · 그래프 엔진이 들어갈 자리다.

### 화면 경로

```
/                     → /concepts 리다이렉트 (Phase 4에서 "오늘"이 홈이 됨)
/concepts             목록 (카테고리·상태 필터, 페이지네이션)
/concepts/new         생성 폼
/concepts/{id}        상세 (마크다운 렌더링, 목차, 탭)
/concepts/{id}/edit   수정 폼
/api/concepts/**      REST (Phase 3 검색·Phase 5 그래프가 쓸 계약)
/api/health           헬스체크
/h2-console           H2 콘솔
/inbox                인박스 목록 · 퀵 캡처 · 상태 필터(미처리/보관함) · 보관 · 삭제 (Phase 2, FEAT-07 완료)
```

---

## 설계 산출물

`docs/` 폴더에 HTML로 있다. 브라우저로 열면 다이어그램까지 렌더링된다.

**`docs/MASTER_프로젝트기준서.html`이 최상위 기준 문서다** — 기획·구조·아키텍처·데이터모델·
진행현황·규칙이 한 문서에 압축돼 있다. 하위 문서와 어긋나면 **이 문서와 코드가 우선**한다.
진행 상황 추적은 `docs/00_프로젝트대시보드.html`을 본다.

| 문서 | 내용 | 상태 |
|------|------|------|
| `MASTER_프로젝트기준서.html` | **전체 맥락 단일 기준** — 기획·구조·아키텍처·진행·규칙 | 최신 |
| `00_프로젝트대시보드.html` | 진행률·로드맵·관리대장·의사결정·리스크·다음 액션 | 최신 |
| `01_시스템설계서.html` | 아키텍처, ERD, 검색·복습·그래프 엔진 설계, 시퀀스 | 최신 |
| `02_기능명세서.html` | 기능 26개 목록, 프로세스 흐름, 상태전이, 인수조건 | 유효 |
| `03_화면설계서.html` | IA, 화면 11종, 와이어프레임, 디자인 시스템 | 대체로 유효 |
| `04_개발일정계획서.html` | 공수 산정, 마일스톤, 속도 보정 방식 | 최신 |
| `05_피처개발명세_Phase1.html` | Phase 1 피처별 화면·API·DB·구현순서·DoD | 최신 (완료 기록으로 전환) |
| `06_피처개발명세_Phase2.html` | Phase 2 — FEAT-07(인박스 등록) 상세, FEAT-08~10 밑그림 | 착수중 |

대시보드의 `PROJECT` 객체(파일 상단 JS)만 고치면 전체가 다시 렌더링된다.
진척률·완료 개수는 자동 계산되므로 직접 쓰지 않는다.

산출물을 새로 만들거나 고칠 때는 `docs/_template/DOC-TEMPLATE.html`을 복사해 쓴다.

---

## 개발 원칙

### 직접 구현할 것 (라이브러리 금지)

| 영역 | 직접 구현 | 쓰지 않을 것 |
|------|-----------|--------------|
| 검색 | 토크나이저 · 역색인 · BM25 랭킹 | H2 전문검색, Elasticsearch |
| 복습 | SM-2 간격반복 | Anki 연동 |
| 학습경로 | DAG 위상정렬 | 그래프 라이브러리의 정렬 기능 |

쓰면 수십 줄로 끝나지만 그러면 배우는 게 없다. 이게 프로젝트의 존재 이유다.

### 계층 경계

도메인 로직은 DB와 HTTP를 몰라야 한다. BM25 점수 계산이나 SM-2 간격 계산은
**DB 없이 값만 넣어 단위 테스트할 수 있어야 한다.**
`SlugGenerator.generate(title, Predicate<String> exists)`가 이 원칙의 작은 선례다 —
중복 판정을 주입받아 저장소 없이 테스트한다.

### 주요 비즈니스 규칙

| ID | 규칙 |
|----|------|
| BR-01 | `DRAFT` 개념은 복습 대상에 포함되지 않는다 |
| BR-02 | AI 생성물은 항상 `DRAFT`로만 진입한다 (검수 강제) |
| BR-03 | 선수(`PREREQUISITE`) 관계는 순환할 수 없다 (DAG 보장) |
| BR-05 | 인박스 등록은 제목 또는 URL 중 하나만 있어도 성립 (캡처 마찰 최소화) |
| BR-06 | 개념 삭제 시 연결된 관계·자료·퀴즈를 함께 삭제 |
| BR-08 | 같은 개념의 퀴즈는 하루 최대 3문항 |

### 주요 의사결정

| ID | 결정 | 이유 |
|----|------|------|
| AD-01 | Java 21 + Spring Boot (당초 Python+FastAPI에서 변경) | 실무 경험 재사용이 더 빠름. Python은 학습 콘텐츠 주제로 다룸 |
| AD-02 | 전문검색 기능 사용 금지 | 검색 엔진 직접 구현이 학습 목표 |
| AD-03 | AI 생성물은 draft로만 진입 | 읽고 고치는 행위 자체가 학습 |
| AD-04 | 1차 릴리스를 Phase 3로 확정 | 담고·정리하고·찾을 수 있으면 완결된 제품 |
| AD-05 | 역색인을 DB 밖 별도 계층으로 | 색인 생명주기를 직접 관리해야 학습이 성립 |
| AD-06 | 주 메뉴 5개 제한 | 메뉴가 많아지면 "무엇부터" 고민이 재발 |
| AD-07 | 문서는 한 단계 앞서서만 작성 | 실측 속도를 모른 채 잡은 뒤쪽 계획은 대부분 틀림 |
| AD-08 | API·DB 명세를 피처 문서에 통합 | 혼자 개발할 때 문서를 오가는 비용이 큼 |
| AD-09 | 빨리 끝나도 일정을 당기지 않음 | 여유분은 테스트·리팩터링·학습에 배정 |
| AD-10 | Thymeleaf 서버 렌더링 | 프로젝트 하나로 끝나 빌드·배포가 단순 |
| AD-11 | H2 파일 모드 | SQLite는 Spring 공식 dialect 없음 |

### UI 원칙

- 미구현 기능은 **숨기지 않고 비활성**으로 두고 `P2`·`P4` 같은 Phase 표시를 단다. 전체 구조가 보여야 한다.
- 상태 배지(`DRAFT`/`PUBLISHED`)는 목록·상세 어디서나 표시한다.
- 빈 화면에도 반드시 다음 행동 버튼을 둔다.
- 색은 의미로 쓴다 — accent=주요 액션, ok=완료·정상, warn=주의·미검수, danger=오류·삭제.
- 화면당 주요 액션 버튼(`btn-primary`)은 하나만.

---

## 실행

```bash
./gradlew bootRun     # http://localhost:8080
./gradlew test        # 테스트 (현재 28건)
./gradlew build       # 전체 빌드
```

H2 콘솔: <http://localhost:8080/h2-console> — JDBC URL `jdbc:h2:file:./data/cortex`, 사용자 `sa`, 비밀번호 없음.

DB 파일(`data/`)은 git에 올리지 않는다. 지우고 재기동하면 시드 5건이 다시 생성된다.

> **주의 — 서버 종료는 `kill -9`를 쓰지 않는다.** H2 파일 모드는 쓰기를 주기적으로 체크포인트하는데,
> `kill -9`(SIGKILL)는 Spring Boot의 종료 훅을 못 타서 마지막 체크포인트 이후 쓰기가 디스크에
> 반영되지 못하고 유실될 수 있다. 2026-08-13에 이렇게 인박스 항목 11건이 통째로 날아간 적 있다
> (콘셉트 시드는 더 일찍 체크포인트돼서 살아남음). `lsof -ti:8080 | xargs kill`(SIGTERM)이나
> `./gradlew --stop` 등 정상 종료를 쓴다. 정말 강제 종료가 필요하면 데이터 유실 가능성을 먼저 알린다.
>
> **참고 — 테스트도 같은 DB 파일을 쓴다.** `application.yaml`에 테스트 전용 프로필이 없어서
> `./gradlew test`(`@SpringBootTest`)가 개발 서버와 동일한 `data/cortex`를 사용한다.
> 테스트 자체는 `@Transactional`로 롤백되지만, `DataSeeder`는 컨텍스트 기동 시 1회 실행되므로
> (트랜잭션 밖) concept 테이블이 비어 있는 상태에서 테스트를 돌리면 그 순간 시드가 실제로 커밋된다.

---

## 로드맵

| Phase | 내용 | 공수 | 상태 |
|-------|------|------|------|
| 1 | 기반 구축 — 개념 CRUD, 목록·상세·편집 | 36h | **완료** (2026-08-11) |
| 2 | 캡처 확보 — 학습 인박스, URL 메타 자동수집, 개념 승격 | 32h | **진행중** (FEAT-07·09 완료) |
| 3 | **검색 완성** — 토크나이저·역색인·BM25 (1차 릴리스) | 57h | 예정 |
| 4 | 학습 루프 — 퀴즈, SM-2 복습, 오늘의 학습, 일일 배치 | 42h | 예정 |
| 5 | **지식 그래프** — 개념 관계, 위상정렬 학습경로, 시각화 | 36h | 예정 |
| 6 | 확장 — 실습 샌드박스, AI 초안 생성, 자료 자동수집, 통계 | 가변 | 예정 |

주 10시간 기준으로 잡은 추정이며 마감은 없다. 일정은 약속이 아니라 규모 감각을 위한 가설이다.

**Phase 3 완료 시점에 한 번 멈춘다.** 최소 2주간 새 기능 없이 쓰기만 하면서
계획서에 없던 불편과 계획서에 있지만 필요 없는 기능을 가려낸다.

---

## 작업 상태 / 다음 단계

<!-- 세션이 끝날 때 이 구역을 갱신한다. 다음 세션의 시작점이 된다. -->

**현재 상태 (2026-08-13 기준)**

Phase 1 완료. 개념을 작성·조회·수정·삭제하고 카테고리·상태로 거를 수 있다.
마크다운 본문이 표·코드블록까지 렌더링되고 h2에서 목차가 자동 추출된다.
개념 편집 화면(SCR-06)을 실사용 피드백으로 개선(미리보기 제거, 입력 툴바 추가, 본문 영역 확대).

**Phase 2 FEAT-07(인박스 등록)·FEAT-09(개념 승격) 완료.** `InboxItem`·`InboxStatus`·`UrlClassifier`·
`InboxService`·`InboxController`·`inbox/list.html` 구현. `/inbox`에서 퀵 입력창에 주제나 URL을 넣으면
서버(`UrlClassifier`)가 자동 분류해 저장하고, 미처리/보관함 상태 칩으로 걸러본다.
사이드내비 "인박스" 메뉴 활성화(레이아웃 fragment `sidenav(page, activeCategory)`로 시그니처 변경 —
`page`가 `'concepts'`/`'inbox'`로 최상위 메뉴 활성 상태를 결정).

승격(FEAT-09)은 별도 화면 없이 `POST /inbox/{id}/promote` → `concept(draft)` 생성 →
`/concepts/{id}/edit`로 리다이렉트하는 방식으로 구현 — 기존 개념 편집 화면(FEAT-06)을 그대로 재사용한다.
`InboxService`가 `ConceptService.create()`를 호출해 slug 생성 로직을 중복 구현하지 않는다.
이중 제출(재클릭·뒤로가기)은 이미 `PROMOTED`면 새로 안 만들고 기존 `promoted_concept_id`로
리다이렉트해서 막는다. 제목이 `Concept.title` 컬럼 상한(200자)을 넘으면 승격 전에 잘라 저장한다.

테스트 28건 통과(기존 16 + `UrlClassifierTest` 4 + `InboxFlowTest` 8). curl로 등록(텍스트/URL)·
빈값 검증·보관·삭제·승격·중복승격 방지 전 경로 확인 완료.

구현 확인된 동작: 한글 제목 `이벤트 루프` → slug `이벤트-루프` / 제목 중복 시 `-2` 접미사 /
제목 없이 저장 시 폼 재표시 + 입력값 보존 / `<script>` 이스케이프 / 없는 개념 404 /
`https://…`로 시작하는 인박스 입력은 URL로, 그 외는 텍스트로 자동 분류 / 인박스 항목 승격 시
draft 개념 생성 후 편집 화면으로 이동, 제목 자동 채움.

**다음 단계 (우선순위 순)**

1. **인박스·승격 며칠 더 써보기** — FEAT-09까지 실제로 써보고 FEAT-08(URL 메타)·
   FEAT-10(자료 연결) 구체화 근거를 모은다.
2. **FEAT-08 또는 FEAT-10 구체화 후 착수** — 지금은 DOC-06 §4·6에 밑그림만 있다.
   URL을 승격하면 제목이 URL 문자열 그대로라 FEAT-08(제목 자동 채움)의 필요성이 이미 보인다.
3. **Phase 2 완료 시 실측 계수 첫 산출** — Claude 대행이 아닌 사람의 실제 개발 속도를
   처음 재는 지점. DOC-04 §6에 따라 v1.2로 갱신.

**주의할 점**

- Phase 1은 Claude가 대신 구현했으므로 소요 시간이 실제 개발 속도가 아니다.
  DOC-04의 실측 계수 보정에 쓸 수 없다. **Phase 2가 사람이 실제로 개발하는 첫 단계다.**
  그 실측 계수는 Phase 3 이후 일정에 반영한다.
- 개념 상세의 자료·실습·퀴즈·관계 탭은 껍데기만 있다. 해당 Phase에서 채운다.
  지금 미리 만들면 스펙 변경으로 재작업이 발생한다.
- 인박스 화면(SCR-02)은 퀵 입력창을 하나만 둔다 — URL인지 텍스트인지는 `UrlClassifier`가
  서버에서 판정한다. BR-05(제목 또는 URL 중 하나만 있어도 성립)를 크로스필드 검증 없이
  만족시키는 설계 선택이다 (DOC-06 §2.3).

---

## 실사용 피드백 백로그

<!-- 직접 써보며 나온 불편·아이디어를 여기 쌓아둔다. 지금 설계·구현하지 않는다 —
     Phase를 정할 근거가 쌓일 때까지 목록으로만 남겨둔다 (AD-07 문서는 한 단계 앞서서만). -->

- **개념 편집 화면(SCR-06) 전반** — 지금 상태(툴바+큰 textarea)로 일단 쓸 만하다고 확인(2026-08-12).
  다만 "이 정도면 끝"으로 못 박지 않는다. 후보로 남겨둔 것:
  - 이미지 파일 업로드 (지금은 외부 URL만 가능)
  - 도형·다이어그램 삽입 (mermaid 등 — 지금은 코드블록 텍스트로 우회)
  - 그 외 편집 경험 전반 (에디터 종류, 단축키 등) — Phase 6 "확장"의 실사용 기반 선별 대상 후보

이 목록은 실사용 검증 단계가 끝나고 Phase 2 범위를 정할 때, 또는 Phase 6 스코프를 잡을 때 다시 꺼내 본다.

## 기술 백로그 (리뷰에서 발견, 급하지 않음)

<!-- 코드 리뷰 중 발견했지만 지금 당장 고칠 이유가 없는 것들. 실제로 문제가 되는 시점(외부 API
     소비자가 생기거나, 버그로 이어지거나)에 다시 꺼낸다. 2026-08-13 Phase 1·2 리뷰에서 발견. -->

- **`ConceptApiController.update()`(PATCH)에 `@Valid` 없음** — 웹 폼 경로(`ConceptController`)는
  항상 Bean Validation을 타지만, REST PATCH 경로는 안 탄다. 그래서 `@Size(max=200)` 같은 제약이
  REST로는 씹힌다. 지금은 이 API를 실제로 쓰는 외부 소비자가 없어 위험이 낮다.
- **REST API 검증 실패 시 에러 포맷이 규약과 다름** — DOC-01 §8.1은 `{code,message,detail}`을
  표준으로 정했지만, `@Valid` 실패(`MethodArgumentNotValidException`)는 `GlobalExceptionHandler`가
  안 잡아서 스프링 기본 400 응답이 나간다. `NotFoundException`만 규약 형식으로 변환되고 있다.
  Phase 3에서 검색 API를 추가하면서 API 소비자가 실제로 생기는 시점에 같이 정리하면 된다.

---

## 작업 로그

### 2026-08-13 (3) — FEAT-09 개념 승격 구현

- 인박스 며칠 써본 피드백(2건): "URL 넣어도 제목/미리보기 없어 막막했다"(FEAT-08 필요),
  "담아둔 걸 어떻게 개념으로 키울지 답답했다"(FEAT-09 필요). 승격이 없으면 인박스가 막다른 길이라는
  게 더 근본적이라 FEAT-09를 먼저 착수하기로 함.
  DOC-06 §5를 밑그림에서 상세 명세로 확장 — 핵심 설계는 **별도 승격 화면을 만들지 않는 것**:
  승격 버튼 → `concept(draft)` 생성 → 기존 개념 편집 화면(FEAT-06)으로 리다이렉트. 새 화면 0개.
- `InboxItem.promote()`, `InboxService.promote()`(ConceptService에 위임, 이중 제출 방지,
  제목 200자 초과 시 자름), `InboxController` POST `/inbox/{id}/promote`, `inbox/list.html`에
  승격 버튼 추가. 테스트 3건 추가(승격 확인, 이중 승격 방지, 제목 길이 절단) — 전체 28건 통과.
  curl로 승격→편집화면 리다이렉트→제목 자동 채움→중복승격 방지까지 전 경로 확인.
- **사고 발생 및 원인 규명**: 직전 세션에서 8080 포트를 `kill -9`로 강제 종료했더니 인박스 항목
  11건이 통째로 사라짐. H2 파일 모드가 체크포인트 전 쓰기를 SIGKILL로 날린 것으로 추정(로그에
  손상 경고는 없음 — 파일 자체는 정상, 최근 쓰기만 유실). 사용자에게 즉시 알리고 11건 재등록.
  CLAUDE.md에 "kill -9 금지, 정상 종료 사용" 경고와 "테스트가 개발 서버와 DB 파일을 공유한다"는
  사실을 실행 섹션에 기록 — 재발 방지용.

### 2026-08-13 (2) — Phase 1·2 검증·리뷰 + 인박스 실사용

- 인박스에 실제 관심 주제 11건 등록 (Python·Docker·Jenkins·AWS·Redis·AI 바이브코딩·
  AI로 자체 Ops 사이트 구축·NoSQL·알고리즘(CS)·클린 아키텍처·MSA 구축) — FEAT-07 첫 실사용.
- **1차(Phase 1) 검증·리뷰** — 코드 재검토, DOC-05(v1.1) FEAT-06 절이 오늘 아침의 에디터 개편
  (미리보기 제거·툴바 추가)을 반영 못 하고 있던 걸 발견해 갱신. `ConceptApiController.update()`(PATCH)에
  `@Valid`가 없어 REST 경로로는 길이 제한 등이 검증되지 않는다는 걸 확인 — 지금 당장 막을 요구는
  없어 개선 후보로만 기록(백로그).
- **2차(Phase 2 FEAT-07) 검증·리뷰** — 코드 재검토 중 실제 버그 발견: `InboxCaptureForm.input`은
  `@Size(max=1000)`인데 `InboxItem.rawText` 컬럼은 `length=500`이라 501~1000자 텍스트 등록 시
  저장 단계에서 예외가 날 수 있었다. `rawText` 컬럼을 1000으로 맞춰 즉시 수정, 회귀 테스트 추가.
  로컬 DB 스키마가 바뀌어 `data/`를 지우고 재기동 — 시드 5건 자동 재생성, 인박스 11건 재등록.
  DOC-06 §9에 발견·수정 내역과 검증 결과 기록.
- 테스트 16 → 25건 (기존 16 + UrlClassifier 4 + InboxFlow 4 + 회귀테스트 1). 전건 통과.
- MASTER KPI(테스트 25건) 갱신.

### 2026-08-13 — 편집 화면 개선 · Phase 2 FEAT-07 구현

- 실사용 피드백 반영(FEAT-06 SCR-06): 미리보기 패널 제거, 입력 보조 툴바 추가
  (H2·굵게·목록·코드·표·링크·이미지 — 커서 위치에 스니펫 삽입), 툴바+textarea를
  `.editor-box` 하나로 묶고 본문 입력창을 `62vh`로 확대. 브라우저 캐시 때문에 변경이
  안 보이는 이슈 있었음 — 하드 리프레시로 해결, 실제 원인은 서버가 이미 최신 CSS를
  주고 있었음(`curl`로 확인).
  이 화면은 "이 정도면 끝"으로 못 박지 않기로 함 — 실사용 피드백 백로그에 후보 남김
  (이미지 업로드, 다이어그램 삽입 등).
- 이미지 렌더링 확인: `MarkdownRenderer`는 raw HTML만 이스케이프하고 마크다운 자체
  이미지 문법(`![]()`)은 그대로 렌더링 — 외부 URL 이미지는 코드 변경 없이 이미 동작.
- **Phase 2 착수.** DOC-06(`06_피처개발명세_Phase2.html`) 작성 —
  FEAT-07(인박스 등록)은 상세, FEAT-08(URL 메타 자동수집)·FEAT-09(개념 승격)·
  FEAT-10(자료 연결)은 밑그림만(AD-07). 설계 결정: SCR-02 퀵 입력창을 하나로 유지하고
  `UrlClassifier`가 URL/텍스트를 서버에서 분류 — BR-05를 크로스필드 검증 없이 만족.
  MASTER·대시보드 관리대장에 DOC-06 등록, Phase 2를 "진행중"으로 표시.
- **FEAT-07 구현 완료.** `com.cortex.inbox` 패키지 신규 — `InboxItem`/`InboxStatus`(도메인),
  `InboxItemRepository`, `UrlClassifier`(순수 함수, `SlugGenerator`와 같은 패턴),
  `InboxService`(register/list/archive/delete), `InboxController`, `inbox/list.html`.
  레이아웃 프래그먼트 `sidenav(activeCategory)` → `sidenav(page, activeCategory)`로 시그니처 변경해
  최상위 메뉴("인박스"/"개념") 활성 상태를 명시적으로 구분 — 기존 concept 템플릿 3곳도 함께 수정.
  `UrlClassifierTest`·`InboxFlowTest` 작성, 전체 테스트 24건 통과. curl로 등록·검증실패·보관·삭제
  전 경로 수동 확인. MASTER·대시보드 진행률(51%, 18/35)·테스트 수(24)·Phase 2 상태 갱신.

### 2026-08-12 — 설계 문서 스택 반영

- DOC-01/04/05를 Python+FastAPI+React 기준에서 Java+Spring Boot+Thymeleaf+H2 기준으로 개정
  (각 v2.0 · v1.1 · v1.1). 실제 소스 코드(`Concept`, `ConceptService`, 템플릿 등)를 근거로
  DB 스키마·DTO·구현 순서를 다시 썼다. 와이어프레임·DoD·학습 포인트처럼 스택 무관한 내용은 원안 유지.
- DOC-04에 **Phase 1 실측 제외** 원칙을 명시: Claude 대행 구현이라 소요 시간이 사람의 속도가 아님.
  실측 계수 산출은 Phase 2 완료 시점으로 미루고, 총 공수·간트차트를 2026-08-12(오늘) 기준으로 재계산.
- 대시보드(00) 자체의 "아키텍처 한눈에" 다이어그램이 React+FastAPI+SQLite로 남아있던 걸 발견해 수정.
  문서 상태가 "최신"으로 표시돼 있어도 본문 다이어그램은 별도로 낡을 수 있다는 교훈.
- MASTER 문서·대시보드 관리대장의 DOC-01/04/05 상태를 `수정필요` → `최신`으로 갱신.
- 리뷰 중 발견: 개념(Concept) **본문 내부 구조**가 어느 문서에도 정의돼 있지 않았음
  (바깥쪽 관계 — 본문·자료·실습·퀴즈·복습·연결개념 — 만 있고, 본문 안을 어떻게 짤지는 공백).
  DOC-02 §6에 F2.1 상세 명세와 "본문 작성 가이드"를 추가 — 시드 데이터가 실제로 따르던 패턴
  (정의 → 핵심특징/직관/구조 → 비교/예시 → 왜 이런가/한계)을 권장 템플릿으로 명문화.
  **스키마로 강제하지 않는다** — 실사용 후 특정 섹션이 검색·퀴즈 생성에 유용하다고 확인되면
  그때 필드로 승격 검토.

### 2026-08-11 — 기획 · 설계 · Phase 1 구현

- 제품 컨셉 확정: 개념 중심 방사형 구조, 3대 루프(캡처·학습·정착), 학습 인박스를 진입점으로.
- 설계 산출물 6종 작성(DOC-00~05). 다이어그램 26개는 mermaid 파서로 문법 검증,
  기능ID·화면ID·API경로·ERD 엔티티가 문서 간 일치하는지 스크립트로 교차 확인.
- 스택 변경: Python+FastAPI+React → **Java+Spring Boot+Thymeleaf**.
  인텔리제이 중심 작업과 기존 Spring 경험을 살리는 쪽이 실용적이라 판단(AD-01).
  이 결정으로 DOC-01/04/05가 낡았고 아직 반영 안 됨.
- `/Users/shpark/project/cortex` 신규 생성. eduplatform과는 완전히 별개 프로젝트.
  Gradle wrapper는 eduplatform에서 복사(9.5.1).
- Phase 1 전체 구현 — 엔티티 5종, 저장소 2종, 서비스 2종, 컨트롤러 4종,
  Thymeleaf 템플릿 5종, CSS 디자인 시스템, 시드 5건.
- 겪은 문제: `List.of(TablesExtension.create())`가 `List<TablesExtension>`으로 추론돼
  `Parser.builder().extensions()`가 요구하는 `Iterable<? extends Extension>`과 안 맞음.
  `List<Extension>`으로 명시해 해결.
- 시드 데이터는 이 프로젝트를 만들며 실제로 다룬 개념(nginx, Apache, 리버스 프록시,
  역색인, TF-IDF)으로 채움 — "개발이 곧 콘텐츠 생산" 전략의 첫 적용.
