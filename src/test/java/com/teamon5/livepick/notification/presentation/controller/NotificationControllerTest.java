package com.teamon5.livepick.notification.presentation.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.msa.common.core.page.CursorResult;
import com.msa.common.web.exception.GlobalExceptionHandler;
import com.teamon5.livepick.notification.application.dto.NotificationListResult;
import com.teamon5.livepick.notification.application.service.NotificationQueryService;
import com.teamon5.livepick.notification.domain.enums.NotificationCategory;
import com.teamon5.livepick.notification.domain.enums.NotificationType;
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

  private final NotificationQueryService service = mock(NotificationQueryService.class);
  private final MockMvc mockMvc = MockMvcBuilders.standaloneSetup(
          new NotificationController(service))
      .setControllerAdvice(new GlobalExceptionHandler())
      .build();

  @Test
  void 알림_목록을_조회하면_200과_응답_형식으로_반환한다() throws Exception {
    when(service.getNotifications(any())).thenReturn(new NotificationListResult(
        CursorResult.of(List.of(notification()), null), 1L));

    mockMvc.perform(get("/api/v1/notifications").header("X-Account-Id", USER_ID))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.notifications[0].notification_type").value("LIVE_STARTED"))
        .andExpect(jsonPath("$.data.notifications[0].payload.live_id").value("live-uuid"))
        .andExpect(jsonPath("$.data.notifications[0].created_at")
            .value("2026-12-01T20:00:00+09:00"))
        .andExpect(jsonPath("$.data.unread_count").value(1))
        .andExpect(jsonPath("$.data.has_next").value(false));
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
  void 사용자_ID가_UUID가_아니면_400이다() throws Exception {
    mockMvc.perform(get("/api/v1/notifications").header("X-Account-Id", "not-uuid"))
        .andExpect(status().isBadRequest());
    verifyNoInteractions(service);
  }

  private Notification notification() {
    return Notification.restore(
        1L,
        UUID.randomUUID(),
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
        false,
        null,
        CREATED_AT,
        null);
  }
}
