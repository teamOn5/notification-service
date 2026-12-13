package com.teamon5.livepick.notification.presentation.controller;

import com.msa.common.auth.AuthUser;
import com.msa.common.auth.CurrentUser;
import com.msa.common.web.response.ApiResponse;
import com.msa.common.web.response.ApiResponses;
import com.teamon5.livepick.notification.application.dto.NotificationTokenRegisterResult;
import com.teamon5.livepick.notification.application.service.NotificationTokenService;
import com.teamon5.livepick.notification.presentation.controller.docs.NotificationTokenControllerDocs;
import com.teamon5.livepick.notification.presentation.dto.NotificationTokenListItemResponse;
import com.teamon5.livepick.notification.presentation.dto.NotificationTokenRegisterRequest;
import com.teamon5.livepick.notification.presentation.dto.NotificationTokenResponse;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/notification-tokens")
@RequiredArgsConstructor
public class NotificationTokenController implements NotificationTokenControllerDocs {

  private final NotificationTokenService notificationTokenService;

  @Override
  @GetMapping
  public ResponseEntity<ApiResponse<List<NotificationTokenListItemResponse>>> getTokens(
      @CurrentUser AuthUser user) {
    List<NotificationTokenListItemResponse> body = notificationTokenService
        .getTokens(user.accountId())
        .stream()
        .map(NotificationTokenListItemResponse::from)
        .toList();
    return ApiResponses.ok(body);
  }

  @Override
  @PostMapping
  public ResponseEntity<ApiResponse<NotificationTokenResponse>> registerToken(
      @CurrentUser AuthUser user,
      @Valid @RequestBody NotificationTokenRegisterRequest request) {
    NotificationTokenRegisterResult result =
        notificationTokenService.register(user.accountId(), request.token(), request.deviceName());
    NotificationTokenResponse body = NotificationTokenResponse.from(result.token());
    return result.created() ? ApiResponses.created(body) : ApiResponses.ok(body);
  }

  @Override
  @PatchMapping("/{tokenId}/deactivate")
  public ResponseEntity<ApiResponse<Void>> deactivateToken(
      @CurrentUser AuthUser user,
      @PathVariable UUID tokenId) {
    notificationTokenService.deactivate(user.accountId(), tokenId);
    return ApiResponses.ok();
  }

  @Override
  @PatchMapping("/{tokenId}/activate")
  public ResponseEntity<ApiResponse<Void>> activateToken(
      @CurrentUser AuthUser user,
      @PathVariable UUID tokenId) {
    notificationTokenService.activate(user.accountId(), tokenId);
    return ApiResponses.ok();
  }

  @Override
  @DeleteMapping("/{tokenId}")
  public ResponseEntity<ApiResponse<Void>> deleteToken(
      @CurrentUser AuthUser user,
      @PathVariable UUID tokenId) {
    notificationTokenService.delete(user.accountId(), tokenId);
    return ApiResponses.ok();
  }
}
