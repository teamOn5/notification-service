package com.teamon5.livepick.notification.presentation.controller;

import com.msa.common.web.response.ApiResponse;
import com.msa.common.web.response.ApiResponses;
import com.teamon5.livepick.notification.application.dto.NotificationTemplateRegisterCommand;
import com.teamon5.livepick.notification.application.service.NotificationTemplateService;
import com.teamon5.livepick.notification.domain.model.NotificationTemplate;
import com.teamon5.livepick.notification.presentation.controller.docs.AdminNotificationTemplateControllerDocs;
import com.teamon5.livepick.notification.presentation.dto.NotificationTemplateRegisterRequest;
import com.teamon5.livepick.notification.presentation.dto.NotificationTemplateResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/notifications/templates")
@RequiredArgsConstructor
public class AdminNotificationTemplateController
    implements AdminNotificationTemplateControllerDocs {

  private final NotificationTemplateService notificationTemplateService;

  @Override
  @PostMapping
  public ResponseEntity<ApiResponse<NotificationTemplateResponse>> registerTemplate(
      @RequestHeader(value = "X-User-Role", required = false) String userRole,
      @Valid @RequestBody NotificationTemplateRegisterRequest request) {
    NotificationTemplateRegisterCommand command =
        new NotificationTemplateRegisterCommand(
            request.notificationType(),
            request.channelType(),
            request.titleTemplate(),
            request.contentTemplate(),
            request.activeOrDefault());
    NotificationTemplate template = notificationTemplateService.register(userRole, command);
    return ApiResponses.created(NotificationTemplateResponse.from(template));
  }
}
