package com.teamon5.livepick.notification.presentation.controller;

import com.msa.common.web.response.ApiResponse;
import com.msa.common.web.response.ApiResponses;
import com.teamon5.livepick.notification.application.dto.NotificationTestSendResult;
import com.teamon5.livepick.notification.application.facade.NotificationTestFacade;
import com.teamon5.livepick.notification.presentation.controller.docs.AdminNotificationTestControllerDocs;
import com.teamon5.livepick.notification.presentation.dto.NotificationTestEventResponse;
import com.teamon5.livepick.notification.presentation.dto.NotificationTestEventSendRequest;
import com.teamon5.livepick.notification.presentation.dto.NotificationTestSendRequest;
import com.teamon5.livepick.notification.presentation.dto.NotificationTestSendResponse;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/notifications/test")
@RequiredArgsConstructor
public class AdminNotificationTestController implements AdminNotificationTestControllerDocs {

  private final NotificationTestFacade notificationTestFacade;

  @Override
  @PostMapping("/templates/{templateId}/send")
  public ResponseEntity<ApiResponse<NotificationTestSendResponse>> sendByTemplate(
      @RequestHeader(value = "X-User-Role", required = false) String userRole,
      @PathVariable UUID templateId,
      @Valid @RequestBody NotificationTestSendRequest request) {
    NotificationTestSendResult result =
        notificationTestFacade.sendByTemplate(userRole, templateId, request.toCommand());
    return ApiResponses.ok(NotificationTestSendResponse.from(result));
  }

  @Override
  @PostMapping("/events")
  public ResponseEntity<ApiResponse<NotificationTestEventResponse>> sendByEvent(
      @RequestHeader(value = "X-User-Role", required = false) String userRole,
      @Valid @RequestBody NotificationTestEventSendRequest request) {
    String eventId =
        notificationTestFacade.publishEvent(
            userRole, request.eventType(), request.toCommand());
    return ApiResponses.created(new NotificationTestEventResponse(eventId, request.eventType()));
  }
}
