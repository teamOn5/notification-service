package com.teamon5.livepick.notification.presentation.controller;

import com.msa.common.web.response.ApiResponse;
import com.msa.common.web.response.ApiResponses;
import com.teamon5.livepick.notification.application.dto.NotificationListResult;
import com.teamon5.livepick.notification.application.dto.NotificationSearchQuery;
import com.teamon5.livepick.notification.application.service.NotificationQueryService;
import com.teamon5.livepick.notification.domain.enums.NotificationCategory;
import com.teamon5.livepick.notification.presentation.controller.docs.NotificationControllerDocs;
import com.teamon5.livepick.notification.presentation.dto.NotificationListResponse;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController implements NotificationControllerDocs {

  private final NotificationQueryService notificationQueryService;

  @Override
  @GetMapping
  public ResponseEntity<ApiResponse<NotificationListResponse>> getNotifications(
      @RequestHeader(value = "X-Account-Id", required = false) UUID userId,
      @RequestParam(required = false) String category,
      @RequestParam(name = "is_read", required = false) Boolean isRead,
      @RequestParam(required = false) String cursor,
      @RequestParam(defaultValue = "20") int size) {
    NotificationListResult result = notificationQueryService.getNotifications(
        new NotificationSearchQuery(userId, parseCategory(category), isRead, cursor, size));
    return ApiResponses.ok(NotificationListResponse.from(result));
  }

  private NotificationCategory parseCategory(String category) {
    return category == null ? null : NotificationCategory.from(category);
  }
}
