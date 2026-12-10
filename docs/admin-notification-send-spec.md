# 관리자 알림 발송 API 명세

관리자가 제목과 본문만 입력해 수신자에게 FCM 푸시를 보내는 정식 API의 명세다. 이 문서는 명세만 다루며 구현은 포함하지 않는다.

상태: 초안 (미구현). 아래 "미결 사항"을 정한 뒤 구현한다.

## 엔드포인트

| 항목 | 값 |
|---|---|
| Method / Path | `POST /api/v1/admin/notifications/send` |
| 권한 | `X-Account-Id`(로그인 사용자)와 `X-User-Role: MANAGER`(Gateway가 전달). 역할이 MANAGER가 아니면 403 |
| Content-Type | `application/json` |
| Controller | `AdminNotificationController` (관리자 API 경로 규칙) |

## 요청

| 필드 | 타입 | 필수 | 규칙 |
|---|---|---|---|
| `recipientUserIds` | UUID 배열 | 예 | 1개 이상 1000개 이하. 중복은 제거하고 처리한다 |
| `title` | 문자열 | 예 | 1자 이상 100자 이하. 공백만 있으면 안 된다 |
| `content` | 문자열 | 예 | 1자 이상 1000자 이하. 공백만 있으면 안 된다 |

```json
{
  "recipientUserIds": [
    "0193c4d5-1111-7000-8000-000000000001",
    "0193c4d5-1111-7000-8000-000000000002"
  ],
  "title": "점검 안내",
  "content": "오늘 밤 2시부터 30분간 서비스 점검이 있어요."
}
```

- 제목과 본문에는 템플릿 변수(`{{변수명}}`)를 쓰지 않는다. 값이 그대로 발송된다.
- 수신자가 `recipientUserIds`에 있어도 활성 PUSH 토큰이 없으면 알림 이력만 남고 발송은 0건이다.

## 응답

처리 완료 후 `201 Created`로 응답한다. 응답 형식은 `ApiResponses.created`를 쓴다.

```json
{
  "status": 201,
  "data": {
    "recipientCount": 2,
    "tokenCount": 3,
    "sentCount": 2,
    "failedCount": 1
  }
}
```

| 필드 | 의미 |
|---|---|
| `recipientCount` | 중복을 제거한 수신자 수 |
| `tokenCount` | 발송 대상이 된 활성 PUSH 토큰 수 |
| `sentCount` | FCM 발송에 성공한 토큰 수 |
| `failedCount` | FCM 발송에 실패한 토큰 수 (발송 이력에 `FAILED`로 남는다) |

## 처리 흐름

1. `@RequireRole(UserRole.MANAGER)`로 역할을 확인한다. 아니면 403.
2. 수신자 UUID를 중복 제거하고, 활성 PUSH 토큰을 한 번에 조회한다.
3. 수신자마다 알림 이력(`notifications`)을 1건 저장한다. 같은 요청의 수신자가 같은 `sourceEventId`를 공유한다.
4. 수신자의 토큰마다 발송 이력(`notification_deliveries`)을 `PENDING`으로 저장하고 FCM에 보낸다.
5. 성공이면 `SENT`(시도 횟수 +1, 발송 시각 기록), 실패이면 `FAILED`(실패 사유 100자까지 기록)로 갱신한다.

## 오류 응답

| 코드 | HTTP | 상황 |
|---|---|---|
| `COMMON4000` (입력값이 올바르지 않습니다) | 400 | 수신자 0명 또는 1000명 초과, 제목·본문 누락 또는 글자 수 초과 |
| `COMMON4030` (접근 권한이 없습니다) | 403 | 관리자가 아님 (인터셉터가 처리) |

## 미결 사항

아래 항목은 정하지 않으면 구현할 수 없다. 기본 제안을 함께 적었다.

1. **알림 타입과 카테고리.** `notifications` 테이블은 `notificationType`과 `category`가 필수다. 제목·본문만 받으므로 저장할 타입이 필요하다. 제안: 관리자 공지용 `NotificationType`(예: `ADMIN_NOTICE`)과 카테고리를 추가한다.
2. **마케팅 여부와 수신 동의.** 광고성 알림이면 사용자의 알림 설정(`NotificationSetting`) 동의를 확인해야 한다. 테스트 발송 API는 이 확인을 하지 않는다. 제안: 이 API는 마케팅 여부를 요청으로 받고, 마케팅이면 동의한 사용자에게만 보낸다.
3. **대상 범위.** 사용자 UUID 목록 외에 전체 사용자나 등급별 발송이 필요한지. 제안: 이번 범위는 UUID 목록만 둔다.
4. **동기·비동기 처리.** 수신자가 많으면 요청 안에서 FCM을 모두 보내기 어렵다. 제안: 1000명 이하는 동기 처리로 시작하고, 필요해지면 Kafka 기반 비동기로 바꾼다.
5. **토큰 무효 처리.** FCM이 토큰을 무효로 응답하면(`UNREGISTERED` 등) 토큰을 비활성화할지. 제안: 비활성화하고 `NotificationToken`의 실패 횟수를 올린다.
6. **재시도.** `FAILED` 발송을 다시 보낼지. 제안: 이번 범위는 재시도하지 않는다. 필요하면 `GAVE_UP` 상태와 함께 설계한다.
7. **연결 링크.** 알림 클릭 시 이동할 `targetLink`를 받을지. 제안: 1차 범위에서는 받지 않는다.
