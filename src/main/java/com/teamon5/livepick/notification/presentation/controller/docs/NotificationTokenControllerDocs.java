package com.teamon5.livepick.notification.presentation.controller.docs;

import com.msa.common.web.response.ApiResponse;
import com.teamon5.livepick.notification.presentation.dto.NotificationTokenRegisterRequest;
import com.teamon5.livepick.notification.presentation.dto.NotificationTokenResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;
import org.springframework.http.ResponseEntity;

@Tag(name = "알림 토큰", description = "회원의 푸시 토큰 API")
public interface NotificationTokenControllerDocs {

  @Operation(summary = "푸시 토큰 등록",
      description = "로그인 회원의 푸시 토큰을 등록한다. 같은 토큰이 이미 있으면 소유자와 기기명을 "
          + "갱신하고 ACTIVE 상태로 되돌린다.")
  @ApiResponses({
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201",
          description = "새 토큰 등록"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
          description = "기존 토큰 갱신"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
          description = "토큰 누락 또는 길이 초과"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
          description = "로그인 필요")
  })
  ResponseEntity<ApiResponse<NotificationTokenResponse>> registerToken(
      @Parameter(description = "로그인 사용자 ID (Gateway가 전달)") UUID userId,
      NotificationTokenRegisterRequest request);
}
