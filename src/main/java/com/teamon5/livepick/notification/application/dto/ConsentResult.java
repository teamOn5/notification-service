package com.teamon5.livepick.notification.application.dto;

import com.teamon5.livepick.notification.domain.enums.ConsentType;
import java.time.LocalDateTime;

public record ConsentResult(ConsentType type, boolean agreed, LocalDateTime processedAt) {}
