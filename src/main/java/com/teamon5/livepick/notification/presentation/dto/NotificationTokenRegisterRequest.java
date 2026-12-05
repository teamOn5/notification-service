package com.teamon5.livepick.notification.presentation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NotificationTokenRegisterRequest(
    @NotBlank @Size(max = 255) String token,
    @Size(max = 50) String deviceName) {}
