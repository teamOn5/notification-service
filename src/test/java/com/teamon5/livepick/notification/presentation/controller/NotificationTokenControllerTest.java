package com.teamon5.livepick.notification.presentation.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.teamon5.livepick.notification.application.dto.NotificationTokenRegisterResult;
import com.teamon5.livepick.notification.application.service.NotificationTokenService;
import com.teamon5.livepick.notification.domain.enums.ChannelType;
import com.teamon5.livepick.notification.domain.enums.TokenStatus;
import com.teamon5.livepick.notification.domain.model.NotificationToken;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class NotificationTokenControllerTest {

  private static final UUID USER_ID = UUID.randomUUID();
  private static final LocalDateTime AT = LocalDateTime.of(2026, 12, 1, 20, 0);

  private final NotificationTokenService service = mock(NotificationTokenService.class);
  private final MockMvc mockMvc =
      MockMvcBuilders.standaloneSetup(new NotificationTokenController(service)).build();

  @Test
  void 새_토큰을_등록하면_201과_내부_ID_없는_응답을_준다() throws Exception {
    when(service.register(eq(USER_ID), eq("fcm-token"), eq("iPhone 16")))
        .thenReturn(new NotificationTokenRegisterResult(token(), true));

    mockMvc.perform(post("/api/v1/notification-tokens")
            .header("X-User-Id", USER_ID)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"token\": \"fcm-token\", \"deviceName\": \"iPhone 16\"}"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.data.channelType").value("PUSH"))
        .andExpect(jsonPath("$.data.status").value("ACTIVE"))
        .andExpect(jsonPath("$.data.updatedAt").value("2026-12-01T20:00:00+09:00"))
        .andExpect(jsonPath("$.data.id").doesNotExist())
        .andExpect(jsonPath("$.data.tokenId").doesNotExist());
  }

  @Test
  void 기존_토큰을_갱신하면_200을_준다() throws Exception {
    when(service.register(any(), any(), any()))
        .thenReturn(new NotificationTokenRegisterResult(token(), false));

    mockMvc.perform(post("/api/v1/notification-tokens")
            .header("X-User-Id", USER_ID)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"token\": \"fcm-token\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.status").value("ACTIVE"));
  }

  @Test
  void 토큰이_없으면_400이고_서비스를_호출하지_않는다() throws Exception {
    mockMvc.perform(post("/api/v1/notification-tokens")
            .header("X-User-Id", USER_ID)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"deviceName\": \"iPhone 16\"}"))
        .andExpect(status().isBadRequest());
    verifyNoInteractions(service);
  }

  @Test
  void 토큰이_255자를_넘으면_400이다() throws Exception {
    mockMvc.perform(post("/api/v1/notification-tokens")
            .header("X-User-Id", USER_ID)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"token\": \"" + "a".repeat(256) + "\"}"))
        .andExpect(status().isBadRequest());
    verifyNoInteractions(service);
  }

  private static NotificationToken token() {
    return NotificationToken.restore(
        1L,
        USER_ID,
        ChannelType.PUSH,
        "fcm-token",
        "iPhone 16",
        TokenStatus.ACTIVE,
        0,
        null,
        null,
        AT,
        AT);
  }
}
