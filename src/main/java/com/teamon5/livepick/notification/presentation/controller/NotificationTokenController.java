package com.teamon5.livepick.notification.presentation.controller;

import com.msa.common.web.response.ApiResponse;
import com.msa.common.web.response.ApiResponses;
import com.teamon5.livepick.notification.application.dto.NotificationTokenRegisterResult;
import com.teamon5.livepick.notification.application.service.NotificationTokenService;
import com.teamon5.livepick.notification.presentation.controller.docs.NotificationTokenControllerDocs;
import com.teamon5.livepick.notification.presentation.dto.NotificationTokenRegisterRequest;
import com.teamon5.livepick.notification.presentation.dto.NotificationTokenResponse;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/notification-tokens")
@RequiredArgsConstructor
public class NotificationTokenController implements NotificationTokenControllerDocs {

  private final NotificationTokenService notificationTokenService;

  @Override
  @PostMapping
  public ResponseEntity<ApiResponse<NotificationTokenResponse>> registerToken(
      @RequestHeader(value = "X-User-Id", required = false) UUID userId,
      @Valid @RequestBody NotificationTokenRegisterRequest request) {
    NotificationTokenRegisterResult result =
        notificationTokenService.register(userId, request.token(), request.deviceName());
    NotificationTokenResponse body = NotificationTokenResponse.from(result.token());
    return result.created() ? ApiResponses.created(body) : ApiResponses.ok(body);
  }
}
