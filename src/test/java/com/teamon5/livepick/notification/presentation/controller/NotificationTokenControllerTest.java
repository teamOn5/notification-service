package com.teamon5.livepick.notification.presentation.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.msa.common.auth.CurrentUserArgumentResolver;
import com.teamon5.livepick.notification.application.dto.NotificationTokenRegisterResult;
import com.teamon5.livepick.notification.application.service.NotificationTokenService;
import com.teamon5.livepick.notification.domain.enums.ChannelType;
import com.teamon5.livepick.notification.domain.enums.TokenStatus;
import com.teamon5.livepick.notification.domain.model.NotificationToken;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class NotificationTokenControllerTest {

  private static final UUID USER_ID = UUID.randomUUID();
  private static final UUID TOKEN_ID = UUID.fromString("33333333-3333-4333-8333-333333333333");
  private static final LocalDateTime AT = LocalDateTime.of(2026, 12, 1, 20, 0);

  private final NotificationTokenService service = mock(NotificationTokenService.class);
  private final MockMvc mockMvc =
      MockMvcBuilders.standaloneSetup(new NotificationTokenController(service))
          .setCustomArgumentResolvers(new CurrentUserArgumentResolver())
          .build();

  @Test
  void 새_토큰을_등록하면_201과_내부_ID_없는_응답을_준다() throws Exception {
    when(service.register(eq(USER_ID), eq("fcm-token"), eq("iPhone 16")))
        .thenReturn(new NotificationTokenRegisterResult(token(), true));

    mockMvc.perform(post("/api/v1/notification-tokens")
            .header("X-Account-Id", USER_ID)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"token\": \"fcm-token\", \"deviceName\": \"iPhone 16\"}"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.data.tokenId").value(TOKEN_ID.toString()))
        .andExpect(jsonPath("$.data.channelType").value("PUSH"))
        .andExpect(jsonPath("$.data.status").value("ACTIVE"))
        .andExpect(jsonPath("$.data.updatedAt").value("2026-12-01T20:00:00+09:00"))
        .andExpect(jsonPath("$.data.id").doesNotExist());
  }

  @Test
  void 기존_토큰을_갱신하면_200을_준다() throws Exception {
    when(service.register(any(), any(), any()))
        .thenReturn(new NotificationTokenRegisterResult(token(), false));

    mockMvc.perform(post("/api/v1/notification-tokens")
            .header("X-Account-Id", USER_ID)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"token\": \"fcm-token\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.status").value("ACTIVE"));
  }

  @Test
  void 토큰이_없으면_400이고_서비스를_호출하지_않는다() throws Exception {
    mockMvc.perform(post("/api/v1/notification-tokens")
            .header("X-Account-Id", USER_ID)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"deviceName\": \"iPhone 16\"}"))
        .andExpect(status().isBadRequest());
    verifyNoInteractions(service);
  }

  @Test
  void 토큰이_255자를_넘으면_400이다() throws Exception {
    mockMvc.perform(post("/api/v1/notification-tokens")
            .header("X-Account-Id", USER_ID)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"token\": \"" + "a".repeat(256) + "\"}"))
        .andExpect(status().isBadRequest());
    verifyNoInteractions(service);
  }

  @Test
  void 내_토큰_목록을_조회하면_200과_원본_토큰_값_없는_목록을_준다() throws Exception {
    when(service.getTokens(USER_ID)).thenReturn(List.of(token()));

    mockMvc.perform(get("/api/v1/notification-tokens")
            .header("X-Account-Id", USER_ID))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data[0].tokenId").value(TOKEN_ID.toString()))
        .andExpect(jsonPath("$.data[0].channelType").value("PUSH"))
        .andExpect(jsonPath("$.data[0].status").value("ACTIVE"))
        .andExpect(jsonPath("$.data[0].deviceName").value("iPhone 16"))
        .andExpect(jsonPath("$.data[0].updatedAt").value("2026-12-01T20:00:00+09:00"))
        .andExpect(jsonPath("$.data[0].token").doesNotExist());
  }

  @Test
  void 토큰을_비활성화하면_서비스에_사용자와_토큰_ID를_넘긴다() throws Exception {
    mockMvc.perform(patch("/api/v1/notification-tokens/{tokenId}/deactivate", TOKEN_ID)
            .header("X-Account-Id", USER_ID))
        .andExpect(status().isOk());
    verify(service).deactivate(USER_ID, TOKEN_ID);
  }

  @Test
  void 토큰을_활성화하면_서비스에_사용자와_토큰_ID를_넘긴다() throws Exception {
    mockMvc.perform(patch("/api/v1/notification-tokens/{tokenId}/activate", TOKEN_ID)
            .header("X-Account-Id", USER_ID))
        .andExpect(status().isOk());
    verify(service).activate(USER_ID, TOKEN_ID);
  }

  @Test
  void 토큰을_삭제하면_서비스에_사용자와_토큰_ID를_넘긴다() throws Exception {
    mockMvc.perform(delete("/api/v1/notification-tokens/{tokenId}", TOKEN_ID)
            .header("X-Account-Id", USER_ID))
        .andExpect(status().isOk());
    verify(service).delete(USER_ID, TOKEN_ID);
  }

  @Test
  void 토큰_ID가_UUID가_아니면_400이고_서비스를_호출하지_않는다() throws Exception {
    mockMvc.perform(delete("/api/v1/notification-tokens/{tokenId}", "not-a-uuid")
            .header("X-Account-Id", USER_ID))
        .andExpect(status().isBadRequest());
    verifyNoInteractions(service);
  }

  private static NotificationToken token() {
    return NotificationToken.restore(
        1L,
        TOKEN_ID,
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
