package com.teamon5.livepick.notification.presentation.controller.docs;

import com.msa.common.web.response.ApiResponse;
import com.teamon5.livepick.notification.presentation.dto.NotificationTemplateRegisterRequest;
import com.teamon5.livepick.notification.presentation.dto.NotificationTemplateResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

@Tag(name = "관리자 알림 템플릿", description = "시스템 관리자의 알림 템플릿 API")
public interface AdminNotificationTemplateControllerDocs {

  @Operation(summary = "알림 템플릿 등록",
      description = "알림 타입과 채널 조합당 템플릿 1개를 등록한다. 변수는 {{변수명}} 형식을 쓴다.")
  @ApiResponses({
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201",
          description = "등록 성공"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
          description = "잘못된 값, 글자 수 초과, 변수 형식 오류"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403",
          description = "관리자가 아님"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409",
          description = "같은 알림 타입·채널 템플릿이 이미 있음")
  })
  ResponseEntity<ApiResponse<NotificationTemplateResponse>> registerTemplate(
      @Parameter(description = "요청 사용자 권한 (Gateway가 X-User-Role 헤더로 전달)") String userRole,
      NotificationTemplateRegisterRequest request);
}
