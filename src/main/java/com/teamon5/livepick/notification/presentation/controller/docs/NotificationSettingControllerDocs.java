package com.teamon5.livepick.notification.presentation.controller.docs;

import com.msa.common.auth.AuthUser;
import com.msa.common.web.response.ApiResponse;
import com.teamon5.livepick.notification.presentation.dto.NotificationSettingResponse;
import com.teamon5.livepick.notification.presentation.dto.NotificationSettingUpdateRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

@Tag(name = "알림 수신 설정", description = "회원의 알림 수신 설정 API")
public interface NotificationSettingControllerDocs {

  @Operation(summary = "알림 수신 설정 조회",
      description = "로그인 회원의 알림 수신 설정을 조회한다. 설정이 없으면 기본값으로 만들어 반환한다.")
  @ApiResponses({
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
          description = "조회 성공"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
          description = "로그인 필요")
  })
  ResponseEntity<ApiResponse<NotificationSettingResponse>> getSetting(
      @Parameter(description = "로그인 사용자 (Gateway가 X-Account-Id 헤더로 전달)") AuthUser user);

  @Operation(summary = "알림 수신 설정 변경",
      description = "보낸 항목만 변경한다. 혜택·쿠폰/야간을 켜면 동의 일시를 기록하고, 끄면 null로 바꾼다. "
          + "동의가 바뀌면 consentResult로 처리 결과를 함께 반환한다.")
  @ApiResponses({
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
          description = "변경 성공"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
          description = "빈 요청(NOTI4006) 또는 혜택·쿠폰 미동의 상태에서 야간 켜기(NOTI4007)"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401",
          description = "로그인 필요")
  })
  ResponseEntity<ApiResponse<NotificationSettingResponse>> updateSetting(
      @Parameter(description = "로그인 사용자 (Gateway가 X-Account-Id 헤더로 전달)") AuthUser user,
      NotificationSettingUpdateRequest request);
}
