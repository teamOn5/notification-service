package com.teamon5.livepick.notification.presentation.controller;

import com.msa.common.web.response.ApiResponse;
import com.msa.common.web.response.ApiResponses;
import com.teamon5.livepick.notification.application.dto.NotificationListResult;
import com.teamon5.livepick.notification.application.dto.NotificationReadAllResult;
import com.teamon5.livepick.notification.application.dto.NotificationReadResult;
import com.teamon5.livepick.notification.application.dto.NotificationSearchQuery;
import com.teamon5.livepick.notification.application.service.NotificationCommandService;
import com.teamon5.livepick.notification.application.service.NotificationQueryService;
import com.teamon5.livepick.notification.application.service.NotificationReadService;
import com.teamon5.livepick.notification.domain.enums.NotificationCategory;
import com.teamon5.livepick.notification.presentation.controller.docs.NotificationControllerDocs;
import com.teamon5.livepick.notification.presentation.dto.NotificationBulkDeleteResponse;
import com.teamon5.livepick.notification.presentation.dto.NotificationListResponse;
import com.teamon5.livepick.notification.presentation.dto.NotificationReadAllResponse;
import com.teamon5.livepick.notification.presentation.dto.NotificationReadResponse;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController implements NotificationControllerDocs {

  private final NotificationQueryService notificationQueryService;
  private final NotificationReadService notificationReadService;
  private final NotificationCommandService notificationCommandService;

  @Override
  @GetMapping
  public ResponseEntity<ApiResponse<NotificationListResponse>> getNotifications(
      @RequestHeader(value = "X-User-Id", required = false) UUID userId,
      @RequestParam(required = false) String category,
      @RequestParam(name = "is_read", required = false) Boolean isRead,
      @RequestParam(required = false) String cursor,
      @RequestParam(defaultValue = "20") int size) {
    NotificationListResult result = notificationQueryService.getNotifications(
        new NotificationSearchQuery(userId, parseCategory(category), isRead, cursor, size));
    return ApiResponses.ok(NotificationListResponse.from(result));
  }

  @Override
  @PatchMapping("/{notificationId}/read")
  public ResponseEntity<ApiResponse<NotificationReadResponse>> readNotification(
      @RequestHeader(value = "X-User-Id", required = false) UUID userId,
      @PathVariable UUID notificationId) {
    NotificationReadResult result = notificationReadService.read(userId, notificationId);
    return ApiResponses.ok(NotificationReadResponse.from(result));
  }

  @Override
  @PatchMapping("/read-all")
  public ResponseEntity<ApiResponse<NotificationReadAllResponse>> readAllNotifications(
      @RequestHeader(value = "X-User-Id", required = false) UUID userId,
      @RequestParam(required = false) String category) {
    NotificationReadAllResult result =
        notificationReadService.readAll(userId, parseCategory(category));
    return ApiResponses.ok(NotificationReadAllResponse.from(result));
  }

  @Override
  @DeleteMapping("/{notificationId}")
  public ResponseEntity<ApiResponse<Void>> deleteNotification(
      @RequestHeader(value = "X-User-Id", required = false) UUID userId,
      @PathVariable UUID notificationId) {
    notificationCommandService.delete(userId, notificationId);
    return ApiResponses.ok();
  }

  @Override
  @DeleteMapping("/read")
  public ResponseEntity<ApiResponse<NotificationBulkDeleteResponse>> deleteReadNotifications(
      @RequestHeader(value = "X-User-Id", required = false) UUID userId,
      @RequestParam(required = false) String category) {
    int deletedCount =
        notificationCommandService.deleteReadNotifications(userId, parseCategory(category));
    return ApiResponses.ok(new NotificationBulkDeleteResponse(deletedCount));
  }

  private NotificationCategory parseCategory(String category) {
    return category == null ? null : NotificationCategory.from(category);
  }
}
