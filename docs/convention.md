# API · 에러 · 통신 규칙

## REST API

- RESTful로 설계하고, 리소스 이름은 복수형 명사를 쓴다.
- 응답은 `ApiResponses`로 만든 `ResponseEntity<ApiResponse<T>>`를 반환한다. 그래야 HTTP 상태 코드와 body의 `status`가 일치한다.
- 페이지네이션: 페이지 번호는 0부터, 기본 크기는 20. `PageConstants`를 쓰고 `PageResult`/`CursorResult`로 반환한다.
- springdoc api-docs 경로: `/api/notifications/v3/api-docs` (Gateway Swagger가 `/notification-service/api/notifications/v3/api-docs`로 참조한다)

### 경로 규칙

| 구분 | 경로 | Controller 예 |
|---|---|---|
| 사용자 | `/api/v1/notifications/**` | `NotificationController` |
| 관리자 | `/api/v1/admin/notifications/**` | `AdminNotificationController` |
| 내부(서비스 간) | `/internal/v1/notifications/**` | `InternalNotificationController` |

- 사용자 토큰·설정 API는 `/api/v1/notification-tokens`, `/api/v1/notification-settings`를 쓴다.
- 관리자, 내부 API는 Controller를 분리한다. 모두 각 도메인의 `presentation/controller`에 둔다.
- 내부 API(`/internal/v1/notifications/**`)는 아직 구현하지 않았다.
- 내부 API는 Gateway로 외부에 노출하지 않는 것을 전제로 한다.
- Gateway는 `/notification-service/**`를 `StripPrefix=1`로 notification-service에 라우팅한다.

## 에러 처리

- 비즈니스 예외는 항상 `BusinessException`을 쓴다.
- 알림 전용 에러는 `NotificationErrorCode` enum(`ErrorCode` 구현)에 정의한다. 처음 필요할 때 해당 도메인의 `domain/exception` 패키지에 만든다.
  - 상수명: 대문자 SNAKE_CASE
  - 코드: `NOTI` + HTTP 상태 3자리 + 순번 1자리. 예: `NOTI4040`(NOT_FOUND), `NOTI4090`(CONFLICT)
  - 코드의 상태값 3자리는 `status()`와 같아야 한다. status는 400~599 범위, 코드는 중복 불가
  - 테스트에서 `ErrorCodeValidator.validate(NotificationErrorCode.values())`로 검증한다.
- `detail`은 로그용이다. 사용자 응답에는 `errorCode.message()`가 쓰인다.
- 잘못된 입력, 권한, 외부 서비스 오류 같은 공통 상황에는 `CommonErrorCode`를 쓴다.

## 인증 · 사용자 식별

- 인증은 공통 모듈 `common-auth`(`com.msa.common.auth`)를 쓴다. 게이트웨이가 넣는 헤더를 모듈이 읽는다.
  - `X-Account-Id`: 사용자 UUID. 헤더를 직접 파싱하지 않는다.
  - `X-User-Role`: 역할 문자열. 역할 검사는 모듈의 `@RequireRole`로 한다.
- 로그인 사용자는 Controller 파라미터에 `@CurrentUser AuthUser user`로 받는다. 서비스에는 `user.accountId()`만 넘기고, 서비스는 `UUID`로 받는다.
- 헤더가 없거나 UUID 형식이 아니면 모듈이 `UNAUTHORIZED`(401, `COMMON4010`)를 던진다. 권한이 부족하면 `FORBIDDEN`(403, `COMMON4030`)이다.
- 관리자 API는 `@RequireRole(UserRole.MANAGER)`로 막는다. 역할 문자열을 파라미터로 받아 서비스에서 직접 비교하지 않는다.
  - 과도기: 관리자 API 중 아직 `X-User-Role`을 직접 읽는 곳은 `@RequireRole` 전환 PR에서 고친다.
- Swagger 문서의 파라미터는 `AuthUser user`로 쓰고, 설명에 게이트웨이가 `X-Account-Id` 헤더로 전달한다고 적는다.

## 내부 API / FeignClient

- `@EnableFeignClients`는 `NotificationServiceApplication`에 선언되어 있다. 현재 `@FeignClient` 인터페이스는 아직 없다.
- 외부 서비스 호출은 `application/client`에 인터페이스(예: `UserClient`)를 두고, Service는 이 인터페이스에만 의존한다.
- FeignClient(`@FeignClient` 인터페이스)와 이를 감싸 `application/client` 인터페이스를 구현하는 어댑터는 `infrastructure/client`에 둔다.
- 호출 대상은 Eureka 서비스 이름으로 지정한다. 예: `@FeignClient(name = "user-service")`
- 내부 API도 `ApiResponse` 형식을 쓰고, 내부 서비스의 에러 코드는 호출한 서비스에 그대로 전파한다.

## Kafka

- 설정: `application.yaml`의 `spring.kafka`
  - 접속 주소: `SPRING_KAFKA_BOOTSTRAP_SERVERS`
  - consumer group: `notification-service`
  - key와 value 모두 String 직렬화
- 다른 서비스가 발행한 이벤트를 소비해 알림을 만드는 흐름이 기본이다. 소비: String을 받아 공통 이벤트 객체로 역직렬화한다. 발행: 공통 이벤트 객체를 String으로 직렬화해서 보낸다.
- Producer와 Consumer는 각 도메인의 `infrastructure/messaging`에 둔다.
- 이벤트 클래스는 `common-event` 1.6.0(`com.msa.common.event.*`)의 것을 쓰고, 직렬화·역직렬화는 `EventJson`을 쓴다.
- 필요한 이벤트 클래스가 `common-event`에 없으면 직접 만들지 말고 개발자에게 확인한다.

## 저장소 역할

| 저장소 | 용도 |
|---|---|
| MySQL (JPA) | 알림, 토큰, 수신 설정 저장 (`infrastructure/mysql`, 사용 중) |
| Redis | 미정 (설정만 있고 사용 코드는 없음) |
| MongoDB | 미정 (설정만 있고 사용 코드는 없음) |

Redis와 MongoDB의 용도는 아직 정해지지 않았다. 데이터를 어느 저장소에 둘지는 구현 전에 개발자에게 확인하고, 정해지면 이 표를 갱신한다.
