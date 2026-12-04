package com.teamon5.livepick.notification.presentation.controller;

import com.msa.common.web.response.ApiResponse;
import com.msa.common.web.response.ApiResponses;
import com.teamon5.livepick.notification.application.service.NotificationSettingService;
import com.teamon5.livepick.notification.presentation.controller.docs.NotificationSettingControllerDocs;
import com.teamon5.livepick.notification.presentation.dto.NotificationSettingResponse;
import com.teamon5.livepick.notification.presentation.dto.NotificationSettingUpdateRequest;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/notification-settings")
@RequiredArgsConstructor
public class NotificationSettingController implements NotificationSettingControllerDocs {

  private final NotificationSettingService notificationSettingService;

  @Override
  @GetMapping
  public ResponseEntity<ApiResponse<NotificationSettingResponse>> getSetting(
      @RequestHeader(value = "X-User-Id", required = false) UUID userId) {
    return ApiResponses.ok(
        NotificationSettingResponse.from(notificationSettingService.get(userId)));
  }

  @Override
  @PatchMapping
  public ResponseEntity<ApiResponse<NotificationSettingResponse>> updateSetting(
      @RequestHeader(value = "X-User-Id", required = false) UUID userId,
      @RequestBody NotificationSettingUpdateRequest request) {
    return ApiResponses.ok(NotificationSettingResponse.from(
        notificationSettingService.update(userId, request.toCommand())));
  }
}
