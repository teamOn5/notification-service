package com.teamon5.livepick.notification.presentation.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.msa.common.auth.CurrentUserArgumentResolver;
import com.msa.common.web.exception.GlobalExceptionHandler;
import com.teamon5.livepick.notification.application.dto.ConsentResult;
import com.teamon5.livepick.notification.application.dto.NotificationSettingUpdateResult;
import com.teamon5.livepick.notification.application.service.NotificationSettingService;
import com.teamon5.livepick.notification.domain.enums.ConsentType;
import com.teamon5.livepick.notification.domain.model.NotificationSetting;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class NotificationSettingControllerTest {

  private static final UUID USER_ID = UUID.randomUUID();
  private static final LocalDateTime AT = LocalDateTime.of(2026, 12, 1, 20, 0);

  private final NotificationSettingService service = mock(NotificationSettingService.class);
  private final MockMvc mockMvc =
      MockMvcBuilders.standaloneSetup(new NotificationSettingController(service))
          .setControllerAdvice(new GlobalExceptionHandler())
          .setCustomArgumentResolvers(new CurrentUserArgumentResolver())
          .build();

  @Test
  void 설정을_조회하면_200과_한국_시간대로_응답한다() throws Exception {
    when(service.get(USER_ID)).thenReturn(setting(false));

    mockMvc.perform(get("/api/v1/notification-settings").header("X-Account-Id", USER_ID))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.allEnabled").value(true))
        .andExpect(jsonPath("$.data.benefitCouponEnabled").value(false))
        .andExpect(jsonPath("$.data.marketingConsentedAt").isEmpty())
        .andExpect(jsonPath("$.data.updatedAt").value("2026-12-01T20:00:00+09:00"))
        .andExpect(jsonPath("$.data.consentResult").doesNotExist());
  }

  @Test
  void 동의를_변경하면_동의_결과를_함께_응답한다() throws Exception {
    when(service.update(eq(USER_ID), any())).thenReturn(new NotificationSettingUpdateResult(
        setting(true), new ConsentResult(ConsentType.MARKETING, true, AT)));

    mockMvc.perform(patch("/api/v1/notification-settings")
            .header("X-Account-Id", USER_ID)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"benefitCouponEnabled\": true}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.benefitCouponEnabled").value(true))
        .andExpect(jsonPath("$.data.marketingConsentedAt").value("2026-12-01T20:00:00+09:00"))
        .andExpect(jsonPath("$.data.consentResult.type").value("MARKETING"))
        .andExpect(jsonPath("$.data.consentResult.agreed").value(true))
        .andExpect(jsonPath("$.data.consentResult.processedAt")
            .value("2026-12-01T20:00:00+09:00"));
  }

  @Test
  void 사용자_ID가_UUID가_아니면_401() throws Exception {
    mockMvc.perform(get("/api/v1/notification-settings").header("X-Account-Id", "not-uuid"))
        .andExpect(status().isUnauthorized());
    verifyNoInteractions(service);
  }

  private NotificationSetting setting(boolean benefitCouponEnabled) {
    return NotificationSetting.restore(1L, USER_ID, true, benefitCouponEnabled, true, true, false,
        benefitCouponEnabled ? AT : null, null, AT);
  }
}
