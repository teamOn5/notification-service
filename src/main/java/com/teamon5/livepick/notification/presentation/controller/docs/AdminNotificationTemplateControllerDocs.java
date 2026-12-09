package com.teamon5.livepick.notification.presentation.controller.docs;

import com.msa.common.core.page.PageResult;
import com.msa.common.web.response.ApiResponse;
import com.teamon5.livepick.notification.domain.enums.ChannelType;
import com.teamon5.livepick.notification.domain.enums.NotificationType;
import com.teamon5.livepick.notification.presentation.dto.NotificationTemplateListItemResponse;
import com.teamon5.livepick.notification.presentation.dto.NotificationTemplateRegisterRequest;
import com.teamon5.livepick.notification.presentation.dto.NotificationTemplateResponse;
import com.teamon5.livepick.notification.presentation.dto.NotificationTemplateUpdateRequest;
import com.teamon5.livepick.notification.presentation.dto.NotificationTemplateUpdateResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;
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

  @Operation(summary = "알림 템플릿 수정",
      description = "바꿀 항목만 보낸다. 알림 타입과 채널은 수정할 수 없다. "
          + "사용 여부를 false로 바꾸면 해당 채널로 발송하지 않는다. 이미 만든 알림에는 영향이 없다.")
  @ApiResponses({
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
          description = "수정 성공"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
          description = "빈 요청, 알림 타입·채널 변경 시도, 글자 수 초과, 변수 형식 오류"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403",
          description = "관리자가 아님"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
          description = "템플릿 없음")
  })
  ResponseEntity<ApiResponse<NotificationTemplateUpdateResponse>> updateTemplate(
      @Parameter(description = "요청 사용자 권한 (Gateway가 X-User-Role 헤더로 전달)") String userRole,
      @Parameter(description = "템플릿 UUID") UUID templateId,
      NotificationTemplateUpdateRequest request);

  @Operation(summary = "알림 템플릿 목록 조회",
      description = "알림 템플릿을 페이지 단위로 조회한다. 알림 타입, 채널, 사용 여부로 거를 수 있다.")
  @ApiResponses({
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
          description = "조회 성공"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
          description = "잘못된 필터 값 또는 페이지 값"),
      @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403",
          description = "관리자가 아님")
  })
  ResponseEntity<ApiResponse<PageResult<NotificationTemplateListItemResponse>>> getTemplates(
      @Parameter(description = "요청 사용자 권한 (Gateway가 X-User-Role 헤더로 전달)") String userRole,
      @Parameter(description = "알림 타입") NotificationType notificationType,
      @Parameter(description = "채널 (IN_APP, PUSH, EMAIL)") ChannelType channelType,
      @Parameter(description = "사용 여부") Boolean isActive,
      @Parameter(description = "페이지 번호, 0부터 시작") int page,
      @Parameter(description = "페이지 크기, 기본 20, 최대 100") int size);
}
