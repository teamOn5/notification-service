package com.teamon5.livepick.notification.presentation.controller.docs;

import com.msa.common.auth.AuthUser;
import com.msa.common.web.response.ApiResponse;
import com.teamon5.livepick.notification.presentation.dto.NotificationBulkDeleteResponse;
import com.teamon5.livepick.notification.presentation.dto.NotificationListResponse;
import com.teamon5.livepick.notification.presentation.dto.NotificationReadAllResponse;
import com.teamon5.livepick.notification.presentation.dto.NotificationReadResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.UUID;
import org.springframework.http.ResponseEntity;

@Tag(name = "알림 내역", description = "회원의 알림 내역 API")
public interface NotificationControllerDocs {

  @Operation(summary = "알림 내역 조회",
      description = "로그인 회원 본인의 최근 30일 알림을 최신순 커서 페이지로 조회한다. 삭제한 알림은 제외한다.")
  @ApiResponses({
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
          description = "조회 성공"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
          description = "지원하지 않는 카테고리(NOTI4008), size 범위 초과, 잘못된 cursor"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
          description = "로그인 필요")
  })
  ResponseEntity<ApiResponse<NotificationListResponse>> getNotifications(
      @Parameter(description = "로그인 사용자 (Gateway가 X-Account-Id 헤더로 전달)") AuthUser user,
      @Parameter(description = "ORDER, PAYMENT, DELIVERY, INQUIRY, LIVE, SHOP, BENEFIT_COUPON, "
          + "SELLER. 없으면 전체") String category,
      @Parameter(description = "false면 안 읽은 알림만. 생략하면 전체") Boolean isRead,
      @Parameter(description = "이전 응답의 next_cursor") String cursor,
      @Parameter(description = "1~50, 기본 20") @Min(1) @Max(50) int size);

  @Operation(summary = "알림 읽음 처리",
      description = "로그인 회원 본인의 알림을 읽음 처리한다. 이미 읽은 알림이면 read_at을 바꾸지 않는다.")
  @ApiResponses({
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
          description = "읽음 처리 성공"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
          description = "알림 없음, 삭제됨, 다른 회원의 알림(NOTI4040)"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
          description = "로그인 필요")
  })
  ResponseEntity<ApiResponse<NotificationReadResponse>> readNotification(
      @Parameter(description = "로그인 사용자 (Gateway가 X-Account-Id 헤더로 전달)") AuthUser user,
      @Parameter(description = "알림 UUID") UUID notificationId);

  @Operation(summary = "알림 모두 읽음 처리",
      description = "로그인 회원의 안 읽은 알림을 한 번에 읽음 처리한다. 변경된 알림이 없어도 200을 반환한다.")
  @ApiResponses({
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
          description = "처리 성공"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
          description = "지원하지 않는 카테고리(NOTI4008)"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
          description = "로그인 필요")
  })
  ResponseEntity<ApiResponse<NotificationReadAllResponse>> readAllNotifications(
      @Parameter(description = "로그인 사용자 (Gateway가 X-Account-Id 헤더로 전달)") AuthUser user,
      @Parameter(description = "ORDER, PAYMENT, DELIVERY, INQUIRY, LIVE, SHOP, BENEFIT_COUPON, "
          + "SELLER. 없으면 전체") String category);

  @Operation(summary = "알림 삭제",
      description = "로그인 회원 본인의 알림 하나를 삭제한다. 소프트 삭제로 삭제 일자만 기록하고, "
          + "실제 삭제는 30일 뒤 배치에서 처리한다.")
  @ApiResponses({
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
          description = "삭제 성공"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
          description = "알림 없음, 이미 삭제됨, 다른 회원의 알림(NOTI4040)"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
          description = "로그인 필요")
  })
  ResponseEntity<ApiResponse<Void>> deleteNotification(
      @Parameter(description = "로그인 사용자 (Gateway가 X-Account-Id 헤더로 전달)") AuthUser user,
      @Parameter(description = "삭제할 알림 UUID") UUID notificationId);

  @Operation(summary = "읽은 알림 일괄 삭제",
      description = "로그인 회원 본인의 읽은 알림을 삭제한다. 안 읽은 알림은 남긴다. "
          + "대상이 없어도 200을 반환한다.")
  @ApiResponses({
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
          description = "삭제 성공. deletedCount에 삭제 건수"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
          description = "지원하지 않는 카테고리(NOTI4008)"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
          description = "로그인 필요")
  })
  ResponseEntity<ApiResponse<NotificationBulkDeleteResponse>> deleteReadNotifications(
      @Parameter(description = "로그인 사용자 (Gateway가 X-Account-Id 헤더로 전달)") AuthUser user,
      @Parameter(description = "ORDER, PAYMENT, DELIVERY, INQUIRY, LIVE, SHOP, BENEFIT_COUPON, "
          + "SELLER. 없으면 전체") String category);
}
