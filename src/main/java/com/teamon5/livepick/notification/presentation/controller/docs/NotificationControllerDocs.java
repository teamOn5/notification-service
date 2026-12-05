package com.teamon5.livepick.notification.presentation.controller.docs;

import com.msa.common.web.response.ApiResponse;
import com.teamon5.livepick.notification.presentation.dto.NotificationListResponse;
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
      @Parameter(description = "로그인 사용자 ID (Gateway가 X-User-Id 헤더로 전달)") UUID userId,
      @Parameter(description = "ORDER, PAYMENT, DELIVERY, INQUIRY, LIVE, SHOP, BENEFIT_COUPON, "
          + "SELLER. 없으면 전체") String category,
      @Parameter(description = "false면 안 읽은 알림만. 생략하면 전체") Boolean isRead,
      @Parameter(description = "이전 응답의 next_cursor") String cursor,
      @Parameter(description = "1~50, 기본 20") @Min(1) @Max(50) int size);
}
