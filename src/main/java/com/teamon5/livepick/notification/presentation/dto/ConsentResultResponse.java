package com.teamon5.livepick.notification.presentation.dto;

import com.teamon5.livepick.notification.application.dto.ConsentResult;
import com.teamon5.livepick.notification.domain.enums.ConsentType;
import java.time.OffsetDateTime;

public record ConsentResultResponse(ConsentType type, boolean agreed, OffsetDateTime processedAt) {

  public static ConsentResultResponse from(ConsentResult result) {
    return new ConsentResultResponse(
        result.type(), result.agreed(), NotificationSettingResponse.toOffset(result.processedAt()));
  }
}
