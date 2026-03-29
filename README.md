# 2026 맑은기술 신입 Back-End 개발자 코딩 과제 이동재

---

## 기술 스택

| 분류 | 기술 |
|------|------|
| Language | Java 25 |
| Framework | Spring Boot 4.0.3 |
| Security | Spring Security + JWT |
| ORM | Spring Data JPA |
| Database | H2 (In-Memory) |
| Build | Gradle |
| Etc | Lombok, p6spy, Springdoc (Swagger) |

---

## 실행 방법

### 사전 요구사항

- Java 25 설치
- Java 24 설치 (Gradle 실행용)
  - Gradle 8.14는 Java 25를 지원하지 않아 Gradle 실행 JVM은 Java 24를 사용합니다
  - 애플리케이션 자체는 `build.gradle`의 toolchain 설정에 의해 Java 25로 실행됩니다

### IntelliJ에서 실행

```
Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JVM → Java 24 선택
```

이후 Application 실행

### 터미널에서 실행

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 24)
./gradlew bootRun
```

### 접속 URL

| 항목 | URL |
|------|-----|
| Swagger UI | http://localhost:8080/swagger-ui.html |
| H2 콘솔 | http://localhost:8080/h2-console |
| Actuator | http://localhost:8080/actuator/health |

**H2 콘솔 접속 정보**
- JDBC URL: `jdbc:h2:mem:test`
- Username: `sa`
- Password: (공백)

---

## Swagger 테스트 방법

### 접속

서버 실행 후 브라우저에서 `http://localhost:8080/swagger-ui.html` 접속

### 인증 토큰 설정

1. 우측 상단 **Authorize** 버튼 클릭
2. `POST /api/auth/login` API에서 로그인하여 응답의 `accessToken` 값 복사
3. **Authorize** 창의 `Value` 입력란에 복사한 토큰 입력 후 **Authorize** 클릭
4. 이후 🔒 표시된 API는 자동으로 토큰이 포함되어 요청됨

---

## 테스트 시나리오

### 시나리오 1. 기본 계정으로 빠른 테스트 (권장)

이메일 인증 없이 사전 등록된 계정으로 바로 테스트할 수 있습니다.

**1단계 — 로그인**
```
POST /api/auth/login
{
  "email": "user1@test.com",
  "password": "password"
}
```
응답의 `accessToken` 복사 → Swagger **Authorize**에 입력

**2단계 — 콘텐츠 생성**
```
POST /api/contents
{
  "title": "테스트 콘텐츠",
  "description": "내용입니다."
}
```

**3단계 — 콘텐츠 목록 조회 (페이징)**
```
GET /api/contents
파라미터: page=0 (기본값, 10개 단위)
```

**4단계 — 콘텐츠 상세 조회 (조회수 +1 확인)**
```
GET /api/contents/1
```
반복 호출 시 `viewCount`가 1씩 증가하는 것을 확인할 수 있습니다.

**5단계 — 콘텐츠 수정**
```
PUT /api/contents/1
{
  "title": "수정된 제목",
  "description": "수정된 내용입니다."
}
```

**6단계 — 콘텐츠 삭제**
```
DELETE /api/contents/1
```

---

### 시나리오 2. 접근 권한 테스트

**타인 콘텐츠 수정 시도 → 403 확인**

1. `user1@test.com`으로 로그인 후 콘텐츠 생성
2. `user2@test.com`으로 재로그인 (Authorize 토큰 교체)
3. user1이 생성한 콘텐츠 수정 시도 → `403 Forbidden` 응답 확인

**ADMIN은 모든 콘텐츠 수정 가능 확인**

1. `admin@google.com`으로 로그인 (비밀번호: `password`)
2. user1 또는 user2가 생성한 콘텐츠 수정 → 성공 확인

---

### 시나리오 3. 검색 및 정렬 테스트

**키워드 검색**
```
GET /api/contents?keyword=테스트
```

**조회수 순 정렬**
```
GET /api/contents?sort=viewCount
```

**키워드 + 조회수 정렬 + 페이지**
```
GET /api/contents?keyword=테스트&sort=viewCount&page=0
```

---

### 시나리오 4. 이메일 인증 회원가입 테스트

Gmail SMTP가 설정된 환경에서 테스트 가능합니다.

**1단계 — 인증번호 발송**
```
POST /api/auth/send-code
{
  "email": "your-email@gmail.com"
}
```

**2단계 — 인증번호 확인**
```
POST /api/auth/verify-code
{
  "email": "your-email@gmail.com",
  "code": "이메일로 받은 6자리 코드"
}
```

**3단계 — 회원가입**
```
POST /api/auth/signup
{
  "username": "newuser",
  "email": "your-email@gmail.com",
  "password": "password123"
}
```

---

## 로그인 방식

**JWT (JSON Web Token) Bearer Token** 방식을 사용합니다.

- 로그인 시 `accessToken` 발급
- 이후 요청 헤더에 `Authorization: Bearer {accessToken}` 추가
- 토큰 유효시간: **1시간**
- 로그인은 **이메일 + 비밀번호** 조합으로 인증합니다

---

## 기본 계정

서버 기동 시 `h2-data.sql`에 의해 아래 계정이 자동 생성됩니다.

| 이메일 | 비밀번호 | 역할 |
|--------|---------|------|
| admin@google.com | password | ADMIN |
| user1@test.com | password | USER |
| user2@test.com | password | USER |

---

## 회원가입 방식 (이메일 인증)

일반 사용자는 이메일 인증 후 회원가입이 가능합니다.

```
1단계  POST /api/auth/send-code    → 이메일로 6자리 인증번호 발송 (유효시간 10분)
2단계  POST /api/auth/verify-code  → 인증번호 검증
3단계  POST /api/auth/signup       → 계정 생성 (USER 역할)
```

> ADMIN 계정은 `h2-data.sql`로 고정 생성되며 회원가입으로 생성 불가합니다.

---

## DB 스키마

### users

| 컬럼명 | 타입 | 설명 |
|--------|------|------|
| id | bigint PK | 고유 아이디 |
| username | varchar(50) | 사용자명 (unique) |
| email | varchar(100) | 이메일 (unique) |
| password | varchar(255) | BCrypt 암호화 비밀번호 |
| role | varchar(20) | 역할 (ADMIN / USER) |
| enabled | boolean | 이메일 인증 완료 여부 |
| created_date | timestamp | 생성일 |

### contents

| 컬럼명 | 타입 | 설명 |
|--------|------|------|
| id | bigint PK | 고유 아이디 |
| title | varchar(100) | 콘텐츠 제목 |
| description | text | 콘텐츠 내용 |
| view_count | bigint | 조회수 |
| created_date | timestamp | 생성일 |
| created_by | varchar(50) | 생성자 이메일 |
| last_modified_date | timestamp | 수정일 |
| last_modified_by | varchar(50) | 수정자 이메일 |

### email_verifications

| 컬럼명 | 타입 | 설명 |
|--------|------|------|
| id | bigint PK | 고유 아이디 |
| email | varchar(100) | 이메일 |
| code | varchar(10) | 인증번호 (6자리) |
| expires_at | timestamp | 만료 시각 |
| verified | boolean | 인증 완료 여부 |
| created_at | timestamp | 생성일 |

---

## 구현 내용

### 필수 구현

#### 콘텐츠 CRUD

| Method | URL | 설명 | 인증 |
|--------|-----|------|------|
| POST | `/api/contents` | 콘텐츠 추가 | 필요 |
| GET | `/api/contents` | 목록 조회 (페이징) | 불필요 |
| GET | `/api/contents/{id}` | 상세 조회 | 불필요 |
| PUT | `/api/contents/{id}` | 콘텐츠 수정 | 필요 |
| DELETE | `/api/contents/{id}` | 콘텐츠 삭제 | 필요 |

#### 로그인 / 인증

| Method | URL | 설명 |
|--------|-----|------|
| POST | `/api/auth/send-code` | 이메일 인증번호 발송 |
| POST | `/api/auth/verify-code` | 인증번호 확인 |
| POST | `/api/auth/signup` | 회원가입 |
| POST | `/api/auth/login` | 로그인 (JWT 발급) |
| POST | `/api/auth/logout` | 로그아웃 |

#### 접근 권한

- 콘텐츠 목록/상세 조회: 비로그인 허용
- 콘텐츠 생성: 로그인 필요
- 콘텐츠 수정/삭제: 작성자 본인 또는 ADMIN만 가능

### 추가 구현

- **Swagger UI** — `/swagger-ui.html`에서 API 명세 및 테스트
- **글로벌 예외 처리** — `@RestControllerAdvice`로 일관된 에러 응답
- **공통 응답 포맷** — `ApiResponse<T>` 래퍼 (`success`, `message`, `data`)
- **인증 오류 응답** — 미인증/권한 없음 시 JSON 형태로 응답 반환
- **p6spy** — SQL 파라미터 포함 쿼리 로깅
- **JPA Auditing** — `createdDate`, `lastModifiedDate` 자동 관리
- **이메일 비동기 발송** — `@Async` + 전용 스레드풀로 API 응답 블로킹 없이 처리
- **인증 코드 자동 정리** — `@Scheduled`로 만료된 인증 레코드 1시간마다 정리
- **단위 테스트** — `ContentsService` 핵심 비즈니스 로직 테스트 (권한 체크, 예외 처리)

---

## 추가 구현 상세

### 회원가입 및 로그인

기본적인 로그인 기능 외에 보안을 고려한 회원가입 프로세스를 구현하였습니다.

- **이메일 인증 기반 회원가입** — 단순 회원가입이 아닌 Gmail SMTP를 통해 6자리 인증번호를 발송하고, 인증이 완료된 이메일에 한해서만 회원가입이 가능하도록 구현하였습니다. 인증번호 유효시간은 10분이며 재발송 시 이전 코드는 자동으로 무효화됩니다.
- **비밀번호 암호화** — 비밀번호는 BCrypt 해시 알고리즘으로 단방향 암호화하여 저장합니다. BCrypt는 단방향 해시라 복호화가 불가능하며, 로그인 시 입력값을 다시 해시하여 저장된 값과 비교하는 방식으로 인증합니다.

### 콘텐츠 목록 조회 기능 확장

페이징 처리 외에 아래 기능을 추가로 제공합니다.

- **키워드 검색** — `?keyword=검색어` 파라미터로 제목 및 내용에 대한 검색이 가능합니다.
- **조회수 순 정렬** — `?sort=viewCount` 파라미터로 조회수가 높은 순으로 정렬하여 조회할 수 있습니다. 기본값은 최신순(`createdDate`)입니다.

---

## 고려사항

### 조회수 증가 동시성 문제

콘텐츠 상세 조회 시 조회수를 1 증가시키는 로직에서 동시성 문제를 고려하였습니다.

**문제 상황**: 엔티티 객체에서 직접 값을 증가시키는 방식은 여러 요청이 동시에 들어올 경우 같은 값을 읽어 증가시키기 때문에 실제보다 적게 카운트될 수 있습니다.

```java
// 문제가 있는 방식 - 동시 요청 시 정확하지 않음
contents.incrementViewCount(); // Java에서 읽어서 +1 후 저장
```

**해결 방법**: DB 레벨에서 직접 값을 증가시키는 UPDATE 쿼리를 사용하여 DB가 원자적으로 처리하도록 설계하였습니다.

```java
// 개선된 방식 - DB가 원자적으로 처리
@Modifying
@Query("UPDATE Contents c SET c.viewCount = c.viewCount + 1 WHERE c.id = :id")
void incrementViewCount(@Param("id") Long id);
```

이 방식은 DB 트랜잭션 레벨에서 처리되어 동시 요청이 들어와도 정확하게 카운트가 증가합니다.

---

## 에러 코드

| HTTP | 발생 상황 |
|------|---------|
| 400 | 입력 검증 실패 / 인증번호 오류·만료 / 미인증 이메일로 가입 시도 |
| 401 | 로그인 실패 / 미인증 계정 로그인 / 토큰 없이 인증 필요 API 접근 |
| 403 | 타인 콘텐츠 수정·삭제 시도 |
| 404 | 존재하지 않는 콘텐츠 |
| 409 | 중복 사용자명 또는 이메일 |
| 500 | 서버 내부 오류 |

---

## 사용한 AI 도구

**Claude (Anthropic)**를 활용하였습니다.

- 기본적인 아키텍처 설계와 코드 작성은 직접 진행하였습니다
- Claude는 구현 후 보완이 필요한 부분을 검토하고 피드백하는 역할을 담당하였습니다
- JWT 인증 필터 및 Security 설정 구현에 일부 도움을 받았습니다
- Swagger 어노테이션(`@Operation`, `@Tag`, `@SecurityRequirement` 등) 작성에 활용하였습니다
- 단위 테스트 코드 작성에 도움을 받았습니다
- README.md 문서 작성에 도움을 받았습니다
