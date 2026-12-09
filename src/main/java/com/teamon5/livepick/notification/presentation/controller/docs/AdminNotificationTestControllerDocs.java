package com.teamon5.livepick.notification.presentation.controller.docs;

import com.msa.common.web.response.ApiResponse;
import com.teamon5.livepick.notification.presentation.dto.NotificationTestSendRequest;
import com.teamon5.livepick.notification.presentation.dto.NotificationTestSendResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;
import org.springframework.http.ResponseEntity;

@Tag(name = "관리자 알림 테스트 발송", description = "알림 발송 경로를 점검하는 관리자 전용 테스트 API")
public interface AdminNotificationTestControllerDocs {

  @Operation(summary = "템플릿으로 테스트 발송",
      description = "등록된 PUSH 템플릿을 골라 수신자에게 발송한다. 변수는 {{변수명}} 자리에 들어갈 값이다. "
          + "수신자별 알림 이력과 발송 이력(FCM 결과)을 저장한다.")
  @ApiResponses({
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
          description = "발송 처리 완료. FCM 실패는 failedCount로 응답한다"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
          description = "수신자 누락, 템플릿 변수 값 누락, 사용 중지된 템플릿"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403",
          description = "관리자가 아님"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
          description = "템플릿 없음")
  })
  ResponseEntity<ApiResponse<NotificationTestSendResponse>> sendByTemplate(
      @Parameter(description = "요청 사용자 권한 (Gateway가 X-User-Role 헤더로 전달)") String userRole,
      @Parameter(description = "템플릿 UUID") UUID templateId,
      NotificationTestSendRequest request);
}
