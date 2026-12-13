package com.teamon5.livepick.notification.presentation.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.msa.common.auth.CurrentUserArgumentResolver;
import com.msa.common.auth.RequireRoleInterceptor;
import com.msa.common.core.page.PageResult;
import com.msa.common.web.exception.GlobalExceptionHandler;
import com.teamon5.livepick.notification.application.service.NotificationTemplateService;
import com.teamon5.livepick.notification.domain.enums.ChannelType;
import com.teamon5.livepick.notification.domain.enums.NotificationType;
import com.teamon5.livepick.notification.domain.model.NotificationTemplate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class AdminNotificationTemplateControllerTest {

  private static final String ACCOUNT_ID = "11111111-1111-4111-8111-111111111111";
  private static final String BODY =
      "{\"notificationType\": \"LIVE_STARTED\", \"channelType\": \"PUSH\","
          + " \"titleTemplate\": \"라이브 시작\", \"contentTemplate\": \"{{live_title}} 시작\"}";

  private final NotificationTemplateService service = mock(NotificationTemplateService.class);
  private final MockMvc mockMvc = MockMvcBuilders.standaloneSetup(
          new AdminNotificationTemplateController(service))
      .setControllerAdvice(new GlobalExceptionHandler())
      .setCustomArgumentResolvers(new CurrentUserArgumentResolver())
      .addInterceptors(new RequireRoleInterceptor())
      .build();

  @Test
  void 관리자가_등록하면_201과_템플릿_ID를_응답한다() throws Exception {
    UUID templateUuid = UUID.randomUUID();
    when(service.register(any()))
        .thenReturn(
            NotificationTemplate.restore(
                1L,
                templateUuid,
                NotificationType.LIVE_STARTED,
                ChannelType.PUSH,
                "라이브 시작",
                "{{live_title}} 시작",
                true,
                LocalDateTime.of(2026, 12, 1, 20, 0),
                LocalDateTime.of(2026, 12, 1, 20, 0)));

    mockMvc.perform(post("/api/v1/admin/notifications/templates")
            .header("X-Account-Id", ACCOUNT_ID)
            .header("X-User-Role", "MANAGER")
            .contentType(MediaType.APPLICATION_JSON)
            .content(BODY))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.data.templateId").value(templateUuid.toString()))
        .andExpect(jsonPath("$.data.notificationType").value("LIVE_STARTED"))
        .andExpect(jsonPath("$.data.channelType").value("PUSH"))
        .andExpect(jsonPath("$.data.isActive").value(true))
        .andExpect(jsonPath("$.data.createdAt").value("2026-12-01T20:00:00+09:00"))
        .andExpect(jsonPath("$.data.id").doesNotExist());
  }

  @Test
  void 관리자가_아니면_등록은_403이고_저장하지_않는다() throws Exception {
    mockMvc.perform(post("/api/v1/admin/notifications/templates")
            .header("X-Account-Id", ACCOUNT_ID)
            .header("X-User-Role", "MEMBER")
            .contentType(MediaType.APPLICATION_JSON)
            .content(BODY))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.code").value("COMMON4030"));
    verifyNoInteractions(service);
  }

  @Test
  void 로그인_헤더가_없으면_401이다() throws Exception {
    mockMvc.perform(get("/api/v1/admin/notifications/templates")
            .header("X-User-Role", "MANAGER"))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.code").value("COMMON4010"));
    verifyNoInteractions(service);
  }

  @Test
  void 제목_템플릿이_누락되면_400이다() throws Exception {
    mockMvc.perform(post("/api/v1/admin/notifications/templates")
            .header("X-Account-Id", ACCOUNT_ID)
            .header("X-User-Role", "MANAGER")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"notificationType\": \"LIVE_STARTED\", \"channelType\": \"PUSH\","
                + " \"contentTemplate\": \"내용\"}"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void 제목_템플릿이_50자를_넘으면_400이다() throws Exception {
    String title = "가".repeat(51);
    mockMvc.perform(post("/api/v1/admin/notifications/templates")
            .header("X-Account-Id", ACCOUNT_ID)
            .header("X-User-Role", "MANAGER")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"notificationType\": \"LIVE_STARTED\", \"channelType\": \"PUSH\","
                + " \"titleTemplate\": \"" + title + "\", \"contentTemplate\": \"내용\"}"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void 관리자가_목록_조회하면_200과_페이지_응답을_반환한다() throws Exception {
    UUID templateUuid = UUID.randomUUID();
    NotificationTemplate template = NotificationTemplate.restore(
        1L, templateUuid, NotificationType.LIVE_STARTED, ChannelType.PUSH,
        "라이브 시작", "{{live_title}} 시작", true,
        LocalDateTime.of(2026, 12, 1, 20, 0), LocalDateTime.of(2026, 12, 1, 20, 0));
    when(service.search(any()))
        .thenReturn(PageResult.of(List.of(template), 0, 20, 1));

    mockMvc.perform(get("/api/v1/admin/notifications/templates")
            .header("X-Account-Id", ACCOUNT_ID)
            .header("X-User-Role", "MANAGER"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.content[0].templateId").value(templateUuid.toString()))
        .andExpect(jsonPath("$.data.content[0].notificationType").value("LIVE_STARTED"))
        .andExpect(jsonPath("$.data.content[0].titleTemplate").value("라이브 시작"))
        .andExpect(jsonPath("$.data.content[0].contentTemplate").value("{{live_title}} 시작"))
        .andExpect(jsonPath("$.data.content[0].isActive").value(true))
        .andExpect(jsonPath("$.data.content[0].updatedAt").value("2026-12-01T20:00:00+09:00"))
        .andExpect(jsonPath("$.data.totalElements").value(1))
        .andExpect(jsonPath("$.data.page").value(0))
        .andExpect(jsonPath("$.data.size").value(20));
  }

  @Test
  void 알림_타입_필터에_없는_값이면_400이다() throws Exception {
    mockMvc.perform(get("/api/v1/admin/notifications/templates")
            .header("X-Account-Id", ACCOUNT_ID)
            .header("X-User-Role", "MANAGER")
            .param("notification_type", "NOT_A_TYPE"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void 관리자가_수정하면_200과_수정된_템플릿을_응답한다() throws Exception {
    UUID templateUuid = UUID.randomUUID();
    when(service.update(any(), any()))
        .thenReturn(
            NotificationTemplate.restore(
                1L,
                templateUuid,
                NotificationType.LIVE_STARTED,
                ChannelType.PUSH,
                "예약한 라이브가 시작됐어요",
                "{{shop_name}}의 {{live_title}} 라이브가 시작됐어요",
                true,
                LocalDateTime.of(2026, 12, 1, 20, 0),
                LocalDateTime.of(2026, 12, 1, 20, 10)));

    mockMvc.perform(patch("/api/v1/admin/notifications/templates/{templateId}", templateUuid)
            .header("X-Account-Id", ACCOUNT_ID)
            .header("X-User-Role", "MANAGER")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"contentTemplate\": \"{{shop_name}}의 {{live_title}} 라이브가 시작됐어요\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.templateId").value(templateUuid.toString()))
        .andExpect(jsonPath("$.data.notificationType").value("LIVE_STARTED"))
        .andExpect(jsonPath("$.data.channelType").value("PUSH"))
        .andExpect(jsonPath("$.data.titleTemplate").value("예약한 라이브가 시작됐어요"))
        .andExpect(jsonPath("$.data.isActive").value(true))
        .andExpect(jsonPath("$.data.updatedAt").value("2026-12-01T20:10:00+09:00"));
  }

  @Test
  void 수정_제목_템플릿이_50자를_넘으면_400이다() throws Exception {
    String title = "가".repeat(51);
    mockMvc.perform(patch("/api/v1/admin/notifications/templates/{templateId}", UUID.randomUUID())
            .header("X-Account-Id", ACCOUNT_ID)
            .header("X-User-Role", "MANAGER")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"titleTemplate\": \"" + title + "\"}"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void 없는_채널이면_400이다() throws Exception {
    mockMvc.perform(post("/api/v1/admin/notifications/templates")
            .header("X-Account-Id", ACCOUNT_ID)
            .header("X-User-Role", "MANAGER")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"notificationType\": \"LIVE_STARTED\", \"channelType\": \"SMS\","
                + " \"titleTemplate\": \"제목\", \"contentTemplate\": \"내용\"}"))
        .andExpect(status().isBadRequest());
  }
}
