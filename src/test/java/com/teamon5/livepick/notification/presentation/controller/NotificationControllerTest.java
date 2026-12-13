package com.teamon5.livepick.notification.presentation.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.msa.common.auth.CurrentUserArgumentResolver;
import com.msa.common.core.error.BusinessException;
import com.msa.common.web.exception.GlobalExceptionHandler;
import com.teamon5.livepick.notification.application.dto.NotificationListResult;
import com.teamon5.livepick.notification.application.dto.NotificationReadAllResult;
import com.teamon5.livepick.notification.application.dto.NotificationReadResult;
import com.teamon5.livepick.notification.application.service.NotificationCommandService;
import com.teamon5.livepick.notification.application.service.NotificationQueryService;
import com.teamon5.livepick.notification.application.service.NotificationReadService;
import com.teamon5.livepick.notification.domain.enums.NotificationCategory;
import com.teamon5.livepick.notification.domain.enums.NotificationType;
import com.teamon5.livepick.notification.domain.exception.NotificationErrorCode;
import com.teamon5.livepick.notification.domain.model.Notification;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class NotificationControllerTest {

  private static final UUID USER_ID = UUID.randomUUID();
  private static final LocalDateTime CREATED_AT = LocalDateTime.of(2026, 12, 1, 20, 0);
  private static final LocalDateTime READ_AT = LocalDateTime.of(2026, 12, 1, 20, 5);

  private final NotificationQueryService service = mock(NotificationQueryService.class);
  private final NotificationReadService readService = mock(NotificationReadService.class);
  private final NotificationCommandService commandService =
      mock(NotificationCommandService.class);
  private final MockMvc mockMvc = MockMvcBuilders.standaloneSetup(
          new NotificationController(service, readService, commandService))
      .setControllerAdvice(new GlobalExceptionHandler())
      .setCustomArgumentResolvers(new CurrentUserArgumentResolver())
      .build();

  @Test
  void 알림을_삭제하면_200을_반환한다() throws Exception {
    UUID notificationId = UUID.randomUUID();

    mockMvc.perform(delete("/api/v1/notifications/{id}", notificationId)
            .header("X-Account-Id", USER_ID))
        .andExpect(status().isOk());
    verify(commandService).delete(USER_ID, notificationId);
  }

  @Test
  void 없거나_이미_삭제된_알림이면_404와_NOTI4040을_반환한다() throws Exception {
    UUID notificationId = UUID.randomUUID();
    doThrow(new BusinessException(NotificationErrorCode.NOTIFICATION_NOT_FOUND))
        .when(commandService).delete(USER_ID, notificationId);

    mockMvc.perform(delete("/api/v1/notifications/{id}", notificationId)
            .header("X-Account-Id", USER_ID))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.code").value("NOTI4040"));
  }

  @Test
  void 삭제할_알림_ID가_UUID가_아니면_400이고_서비스를_호출하지_않는다() throws Exception {
    mockMvc.perform(delete("/api/v1/notifications/not-uuid")
            .header("X-Account-Id", USER_ID))
        .andExpect(status().isBadRequest());
    verifyNoInteractions(commandService);
  }

  @Test
  void 읽은_알림을_일괄_삭제하면_삭제_건수를_반환한다() throws Exception {
    when(commandService.deleteReadNotifications(USER_ID, null)).thenReturn(12);

    mockMvc.perform(delete("/api/v1/notifications/read").header("X-Account-Id", USER_ID))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.deletedCount").value(12));
  }

  @Test
  void 일괄_삭제에_카테고리를_주면_서비스에_카테고리를_전달한다() throws Exception {
    when(commandService.deleteReadNotifications(eq(USER_ID), eq(NotificationCategory.LIVE)))
        .thenReturn(3);

    mockMvc.perform(delete("/api/v1/notifications/read")
            .header("X-Account-Id", USER_ID)
            .param("category", "LIVE"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.deletedCount").value(3));
  }

  @Test
  void 일괄_삭제에서_지원하지_않는_카테고리이면_400과_NOTI4008을_반환한다() throws Exception {
    mockMvc.perform(delete("/api/v1/notifications/read")
            .header("X-Account-Id", USER_ID)
            .param("category", "UNKNOWN"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("NOTI4008"));
    verifyNoInteractions(commandService);
  }

  @Test
  void 알림을_읽음_처리하면_200과_읽음_상태를_반환한다() throws Exception {
    UUID notificationId = UUID.randomUUID();
    when(readService.read(USER_ID, notificationId)).thenReturn(new NotificationReadResult(
        notification(notificationId, true, READ_AT), 2L));

    mockMvc.perform(patch("/api/v1/notifications/{id}/read", notificationId)
            .header("X-Account-Id", USER_ID))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.notificationId").value(notificationId.toString()))
        .andExpect(jsonPath("$.data.isRead").value(true))
        .andExpect(jsonPath("$.data.readAt").value("2026-12-01T20:05:00+09:00"))
        .andExpect(jsonPath("$.data.unreadCount").value(2));
  }

  @Test
  void 본인_알림이_아니면_404와_NOTI4040을_반환한다() throws Exception {
    UUID notificationId = UUID.randomUUID();
    when(readService.read(USER_ID, notificationId))
        .thenThrow(new BusinessException(NotificationErrorCode.NOTIFICATION_NOT_FOUND));

    mockMvc.perform(patch("/api/v1/notifications/{id}/read", notificationId)
            .header("X-Account-Id", USER_ID))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.code").value("NOTI4040"));
  }

  @Test
  void 알림_ID가_UUID가_아니면_400이고_서비스를_호출하지_않는다() throws Exception {
    mockMvc.perform(patch("/api/v1/notifications/not-uuid/read")
            .header("X-Account-Id", USER_ID))
        .andExpect(status().isBadRequest());
    verifyNoInteractions(readService);
  }

  @Test
  void 모두_읽음_처리하면_200과_변경_건수를_반환한다() throws Exception {
    when(readService.readAll(USER_ID, null)).thenReturn(new NotificationReadAllResult(3, 0L));

    mockMvc.perform(patch("/api/v1/notifications/read-all").header("X-Account-Id", USER_ID))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.updatedCount").value(3))
        .andExpect(jsonPath("$.data.unreadCount").value(0));
  }

  @Test
  void 모두_읽음_처리에서_카테고리를_지정하면_서비스에_전달한다() throws Exception {
    when(readService.readAll(USER_ID, NotificationCategory.LIVE))
        .thenReturn(new NotificationReadAllResult(1, 4L));

    mockMvc.perform(patch("/api/v1/notifications/read-all")
            .header("X-Account-Id", USER_ID)
            .param("category", "LIVE"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.updatedCount").value(1));
  }

  @Test
  void 모두_읽음_처리에서_지원하지_않는_카테고리이면_400과_NOTI4008을_반환한다() throws Exception {
    mockMvc.perform(patch("/api/v1/notifications/read-all")
            .header("X-Account-Id", USER_ID)
            .param("category", "UNKNOWN"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("NOTI4008"));
    verifyNoInteractions(readService);
  }

  @Test
  void 알림_목록을_조회하면_200과_응답_형식으로_반환한다() throws Exception {
    when(service.getNotifications(any())).thenReturn(new NotificationListResult(
        List.of(notification()), null, false, 1L));

    mockMvc.perform(get("/api/v1/notifications").header("X-Account-Id", USER_ID))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.notifications[0].notificationType").value("LIVE_STARTED"))
        .andExpect(jsonPath("$.data.notifications[0].payload.live_id").value("live-uuid"))
        .andExpect(jsonPath("$.data.notifications[0].createdAt")
            .value("2026-12-01T20:00:00+09:00"))
        .andExpect(jsonPath("$.data.unreadCount").value(1))
        .andExpect(jsonPath("$.data.hasNext").value(false));
  }

  @Test
  void 지원하지_않는_카테고리이면_400과_NOTI4008을_반환한다() throws Exception {
    mockMvc.perform(get("/api/v1/notifications")
            .header("X-Account-Id", USER_ID)
            .param("category", "UNKNOWN"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("NOTI4008"));
  }

  @Test
  void size가_50을_넘으면_400이고_서비스를_호출하지_않는다() throws Exception {
    mockMvc.perform(get("/api/v1/notifications")
            .header("X-Account-Id", USER_ID)
            .param("size", "51"))
        .andExpect(status().isBadRequest());
    verifyNoInteractions(service);
  }

  @Test
  void 사용자_ID가_UUID가_아니면_401이다() throws Exception {
    mockMvc.perform(get("/api/v1/notifications").header("X-Account-Id", "not-uuid"))
        .andExpect(status().isUnauthorized());
    verifyNoInteractions(service);
  }

  @Test
  void 로그인_헤더가_없으면_401이다() throws Exception {
    mockMvc.perform(get("/api/v1/notifications"))
        .andExpect(status().isUnauthorized());
    verifyNoInteractions(service);
  }

  private Notification notification() {
    return notification(UUID.randomUUID(), false, null);
  }

  private Notification notification(UUID notificationUuid, boolean read, LocalDateTime readAt) {
    return Notification.restore(
        1L,
        notificationUuid,
        USER_ID,
        UUID.randomUUID(),
        null,
        NotificationType.LIVE_STARTED,
        NotificationCategory.LIVE,
        false,
        "예약한 라이브가 시작됐어요",
        "겨울 니트 특가 라이브가 지금 시작됐어요",
        "{\"live_id\":\"live-uuid\"}",
        "/lives/live-uuid",
        read,
        readAt,
        CREATED_AT,
        null);
  }
}
