package com.teamon5.livepick.notification.presentation.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.msa.common.auth.CurrentUserArgumentResolver;
import com.msa.common.auth.RequireRoleInterceptor;
import com.msa.common.web.exception.GlobalExceptionHandler;
import com.teamon5.livepick.notification.application.dto.NotificationTestSendResult;
import com.teamon5.livepick.notification.application.facade.NotificationTestFacade;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class AdminNotificationTestControllerTest {

  private static final String ACCOUNT_ID = "11111111-1111-4111-8111-111111111111";
  private static final String TEMPLATE_SEND_BODY =
      "{\"recipientUserIds\": [\"" + UUID.randomUUID() + "\"],"
          + " \"variables\": {\"live_title\": \"특가\"}}";
  private static final String EVENT_BODY =
      "{\"eventType\": \"LIVE_STARTED\", \"recipientUserIds\": [\"" + UUID.randomUUID() + "\"],"
          + " \"variables\": {\"live_title\": \"특가\"}}";

  private final NotificationTestFacade facade = mock(NotificationTestFacade.class);
  private final MockMvc mockMvc = MockMvcBuilders.standaloneSetup(
          new AdminNotificationTestController(facade))
      .setControllerAdvice(new GlobalExceptionHandler())
      .setCustomArgumentResolvers(new CurrentUserArgumentResolver())
      .addInterceptors(new RequireRoleInterceptor())
      .build();

  @Test
  void 관리자가_템플릿으로_발송하면_200과_발송_집계를_응답한다() throws Exception {
    when(facade.sendByTemplate(any(), any()))
        .thenReturn(new NotificationTestSendResult(1, 2, 1, 1));

    mockMvc.perform(post("/api/v1/admin/notifications/test/templates/{templateId}/send",
            UUID.randomUUID())
            .header("X-Account-Id", ACCOUNT_ID)
            .header("X-User-Role", "MANAGER")
            .contentType(MediaType.APPLICATION_JSON)
            .content(TEMPLATE_SEND_BODY))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.recipientCount").value(1))
        .andExpect(jsonPath("$.data.tokenCount").value(2))
        .andExpect(jsonPath("$.data.sentCount").value(1))
        .andExpect(jsonPath("$.data.failedCount").value(1));
  }

  @Test
  void 관리자가_아니면_템플릿_발송은_403이고_발송하지_않는다() throws Exception {
    mockMvc.perform(post("/api/v1/admin/notifications/test/templates/{templateId}/send",
            UUID.randomUUID())
            .header("X-Account-Id", ACCOUNT_ID)
            .header("X-User-Role", "MEMBER")
            .contentType(MediaType.APPLICATION_JSON)
            .content(TEMPLATE_SEND_BODY))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.code").value("COMMON4030"));
    verifyNoInteractions(facade);
  }

  @Test
  void 수신자가_비어_있으면_템플릿_발송은_400이다() throws Exception {
    mockMvc.perform(post("/api/v1/admin/notifications/test/templates/{templateId}/send",
            UUID.randomUUID())
            .header("X-Account-Id", ACCOUNT_ID)
            .header("X-User-Role", "MANAGER")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"recipientUserIds\": []}"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void 관리자가_이벤트_테스트를_요청하면_201과_이벤트_ID를_응답한다() throws Exception {
    when(facade.publishEvent(any(), any())).thenReturn("event-1");

    mockMvc.perform(post("/api/v1/admin/notifications/test/events")
            .header("X-Account-Id", ACCOUNT_ID)
            .header("X-User-Role", "MANAGER")
            .contentType(MediaType.APPLICATION_JSON)
            .content(EVENT_BODY))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.data.eventId").value("event-1"))
        .andExpect(jsonPath("$.data.eventType").value("LIVE_STARTED"));
  }

  @Test
  void 관리자가_아니면_이벤트_테스트는_403이고_발행하지_않는다() throws Exception {
    mockMvc.perform(post("/api/v1/admin/notifications/test/events")
            .header("X-Account-Id", ACCOUNT_ID)
            .header("X-User-Role", "MEMBER")
            .contentType(MediaType.APPLICATION_JSON)
            .content(EVENT_BODY))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.code").value("COMMON4030"));
    verifyNoInteractions(facade);
  }

  @Test
  void 지원하지_않는_이벤트_종류면_400이다() throws Exception {
    mockMvc.perform(post("/api/v1/admin/notifications/test/events")
            .header("X-Account-Id", ACCOUNT_ID)
            .header("X-User-Role", "MANAGER")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"eventType\": \"NOT_AN_EVENT\", \"recipientUserIds\": [\""
                + UUID.randomUUID() + "\"]}"))
        .andExpect(status().isBadRequest());
  }
}
