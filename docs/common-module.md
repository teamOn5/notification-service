# 공통 모듈 (`com.msa.common.*`)

GitHub Packages(`https://maven.pkg.github.com/teamon5/common-module`)에서 받는다.
사용 전에 실제 클래스와 메서드를 확인하고, 구현을 추측하지 않는다. 소스 jar 위치는 `~/.gradle/caches/modules-2/files-2.1/com.teamon5/`이다.
공통 모듈이 이미 제공하는 기능은 서비스 안에 다시 구현하지 않는다.

## common-core 0.2.1 (`com.msa.common.core`)

클래스 목록은 0.2.1 jar에서 확인했다. 메서드 시그니처는 0.1.0 소스 기준이므로 바뀌었는지 소스 jar로 다시 확인한다.

- `error`
  - `ErrorCode`: `status()`, `code()`, `message()`
  - `CommonErrorCode`: INVALID_INPUT, NOT_FOUND, CONFLICT, EXTERNAL_SERVICE_ERROR 등 공통 에러
  - `BusinessException(errorCode)`, `(errorCode, detail)`, `(errorCode, cause)`
  - `ErrorCodeValidator.validate(ErrorCode[])`
- `page`
  - `PageConstants`: `DEFAULT_PAGE=0`, `DEFAULT_SIZE=20`, `MAX_SIZE=100`
  - `PageResult<T>`: `of(content, page, size, totalElements)`, `map()`
  - `CursorResult<T>`: `of(content, nextCursor)`, `map()`
- `type`: `MediaType`, `ShopRole`, `UserRole`

## common-web 0.1.0 (`com.msa.common.web`)

- `response`
  - `ApiResponse<T>`: `status`, `code`, `message`, `data`, `errors`, `timestamp`
  - `ApiResponses`: `ok(data)`, `ok()`, `created(data)`, `fail(errorCode)`. 반환형은 `ResponseEntity<ApiResponse<T>>`
  - `FieldErrorResponse`, `SuccessCode`(`COMMON2000`, `COMMON2010`)
- `exception.GlobalExceptionHandler`
  - 자동 설정(`CommonWebAutoConfiguration`)으로 등록된다.
  - `BusinessException`, 검증 예외, 타입 불일치, 404, 405, 그 밖의 `Exception`을 처리한다.
  - 같은 예외를 처리하는 `@RestControllerAdvice`를 서비스 안에 만들지 않는다.

## common-monitoring 0.2.0 (`com.msa.common.monitoring`)

아래 기본값 목록은 0.1.2 기준으로 적었다. 0.2.0에서 바뀌었는지 소스로 확인하기 전까지는 참고용이다.

EnvironmentPostProcessor가 가장 낮은 우선순위로 아래 기본값을 넣는다. 이 설정들을 `application.yaml`에 다시 작성하지 않는다.

- `management.endpoints.web.exposure.include=health,info,prometheus`
- `management.metrics.tags.application=${spring.application.name}`
- `management.metrics.distribution.percentiles-histogram.http.server.requests=true`
- `eureka.instance.metadata-map[prometheus.scrape|prometheus.path]`
- `eureka.instance.prefer-ip-address=true`

## common-auth 0.3.0 (`com.msa.common.auth`)

게이트웨이가 넣은 헤더로 현재 사용자와 역할을 확인한다. 자동 설정(`CommonAuthAutoConfiguration`)이 리졸버와 인터셉터를 전역 등록한다.

- 헤더 상수 `AuthHeaders`: `X-Account-Id`, `X-User-Role`, `X-Internal-Token`
- `@CurrentUser AuthUser user`: `AuthUser(UUID accountId, UserRole role)`를 주입한다. `required` 기본값은 true이고, 누락 시 401이다. 역할이 없으면 `MEMBER`다.
- `@RequireRole(UserRole...)`: 메서드나 클래스에 붙인다. 메서드 값이 클래스 값보다 우선한다. 헤더 없음은 401, 역할 불일치는 403이다.
- `AuthContextHolder.current()` / `require()`: 요청 중 현재 사용자를 ThreadLocal로 본다. 비동기 스레드, Kafka 소비자, 스케줄러에서는 보이지 않으므로 `accountId`를 명시적으로 넘긴다.
- `AccessRuleFilter`와 `AccessRule`: yaml(`common.auth.access-rules`)로 경로·메서드별 접근 규칙을 설정한다.
- `internal` 패키지: 서비스 간 호출용 `X-Internal-Token` 서명·검증(`InternalTokenSigner`, `InternalTokenFilter`)과 Feign·RestClient용 인터셉터가 있다.
  - `InternalTokenFeignInterceptor`는 전역 빈으로 등록하지 않는다. 외부 API로 토큰이 새지 않도록 클라이언트별 `@FeignClient(configuration = ...)`에만 붙인다.
  - notification-service는 아직 Feign 호출이 없어 이 설정을 쓰지 않는다.
- 검증되지 않은 항목: `internal-token` 기본 모드와 `access-rules-enabled` 기본값은 소스 확인 전이다. 설정을 바꾸기 전에 `CommonAuthAutoConfiguration`을 다시 확인한다.

## common-event 1.6.0 (`com.msa.common.event`)

- 공통: `EventEnvelope`, `EventJson`, `EventPayload`, `EventTopics`, `AggregateType`, `EventErrorCode`
- `EventJson`: `toJson`, `fromJson`, `readEventType`, `readEventId`를 쓴다(`NotificationTestEventPublisherImpl`, `NotificationTestEventConsumer`에서 사용 중).
- 도메인별 패키지: `coupon`, `example`, `live`, `order`, `product`, `shop`. 각 도메인의 `*Event`, `*EventType` 클래스가 있다.
- **공통 이벤트 클래스를 임의로 만들지 않는다.** 필요한 이벤트가 없으면 먼저 개발자에게 문의한다.
- 이 문서는 클래스 이름만 확인했다. 메서드 시그니처는 소스 jar로 확인한다.
