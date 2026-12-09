package com.teamon5.livepick.notification.presentation.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.teamon5.livepick.notification.application.dto.NotificationTestSendResult;
import com.teamon5.livepick.notification.application.facade.NotificationTestFacade;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class AdminNotificationTestControllerTest {

  private static final String TEMPLATE_SEND_BODY =
      "{\"recipientUserIds\": [\"" + UUID.randomUUID() + "\"],"
          + " \"variables\": {\"live_title\": \"특가\"}}";

  private final NotificationTestFacade facade = mock(NotificationTestFacade.class);
  private final MockMvc mockMvc =
      MockMvcBuilders.standaloneSetup(new AdminNotificationTestController(facade)).build();

  @Test
  void 관리자가_템플릿으로_발송하면_200과_발송_집계를_응답한다() throws Exception {
    when(facade.sendByTemplate(any(), any(), any()))
        .thenReturn(new NotificationTestSendResult(1, 2, 1, 1));

    mockMvc.perform(post("/api/v1/admin/notifications/test/templates/{templateId}/send",
            UUID.randomUUID())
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
  void 수신자가_비어_있으면_템플릿_발송은_400이다() throws Exception {
    mockMvc.perform(post("/api/v1/admin/notifications/test/templates/{templateId}/send",
            UUID.randomUUID())
            .header("X-User-Role", "MANAGER")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"recipientUserIds\": []}"))
        .andExpect(status().isBadRequest());
  }
}
