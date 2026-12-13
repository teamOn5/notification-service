package com.teamon5.livepick.notification.presentation.controller;

import com.msa.common.auth.RequireRole;
import com.msa.common.core.page.PageResult;
import com.msa.common.core.type.UserRole;
import com.msa.common.web.response.ApiResponse;
import com.msa.common.web.response.ApiResponses;
import com.teamon5.livepick.notification.application.dto.NotificationTemplateRegisterCommand;
import com.teamon5.livepick.notification.application.dto.NotificationTemplateSearchQuery;
import com.teamon5.livepick.notification.application.service.NotificationTemplateService;
import com.teamon5.livepick.notification.domain.enums.ChannelType;
import com.teamon5.livepick.notification.domain.enums.NotificationType;
import com.teamon5.livepick.notification.domain.model.NotificationTemplate;
import com.teamon5.livepick.notification.presentation.controller.docs.AdminNotificationTemplateControllerDocs;
import com.teamon5.livepick.notification.presentation.dto.NotificationTemplateListItemResponse;
import com.teamon5.livepick.notification.presentation.dto.NotificationTemplateRegisterRequest;
import com.teamon5.livepick.notification.presentation.dto.NotificationTemplateResponse;
import com.teamon5.livepick.notification.presentation.dto.NotificationTemplateUpdateRequest;
import com.teamon5.livepick.notification.presentation.dto.NotificationTemplateUpdateResponse;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/notifications/templates")
@RequireRole(UserRole.MANAGER)
@RequiredArgsConstructor
public class AdminNotificationTemplateController
    implements AdminNotificationTemplateControllerDocs {

  private final NotificationTemplateService notificationTemplateService;

  @Override
  @PostMapping
  public ResponseEntity<ApiResponse<NotificationTemplateResponse>> registerTemplate(
      @Valid @RequestBody NotificationTemplateRegisterRequest request) {
    NotificationTemplateRegisterCommand command =
        new NotificationTemplateRegisterCommand(
            request.notificationType(),
            request.channelType(),
            request.titleTemplate(),
            request.contentTemplate(),
            request.activeOrDefault());
    NotificationTemplate template = notificationTemplateService.register(command);
    return ApiResponses.created(NotificationTemplateResponse.from(template));
  }

  @Override
  @GetMapping
  public ResponseEntity<ApiResponse<PageResult<NotificationTemplateListItemResponse>>> getTemplates(
      @RequestParam(name = "notification_type", required = false) NotificationType notificationType,
      @RequestParam(name = "channel_type", required = false) ChannelType channelType,
      @RequestParam(name = "is_active", required = false) Boolean isActive,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    NotificationTemplateSearchQuery query =
        new NotificationTemplateSearchQuery(notificationType, channelType, isActive, page, size);
    PageResult<NotificationTemplate> result = notificationTemplateService.search(query);
    return ApiResponses.ok(result.map(NotificationTemplateListItemResponse::from));
  }

  @Override
  @PatchMapping("/{templateId}")
  public ResponseEntity<ApiResponse<NotificationTemplateUpdateResponse>> updateTemplate(
      @PathVariable UUID templateId,
      @Valid @RequestBody NotificationTemplateUpdateRequest request) {
    NotificationTemplate template =
        notificationTemplateService.update(templateId, request.toCommand());
    return ApiResponses.ok(NotificationTemplateUpdateResponse.from(template));
  }
}
