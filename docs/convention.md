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

- 관리자, 내부 API는 Controller를 분리한다. 모두 각 도메인의 `presentation/controller`에 둔다.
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

## 내부 API / FeignClient

- `@EnableFeignClients`는 `NotificationServiceApplication`에 선언되어 있다.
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
- `common-event`가 나오기 전에는 이벤트 클래스를 구현하지 않는다. 작업이 필요하면 먼저 개발자에게 확인한다.

## 저장소 역할

| 저장소 | 용도 |
|---|---|
| MySQL (JPA) | 미정 |
| Redis | 미정 |
| MongoDB | 미정 |

용도가 아직 정해지지 않았다. 데이터를 어느 저장소에 둘지는 구현 전에 개발자에게 확인하고, 정해지면 이 표를 갱신한다.
