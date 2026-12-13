package com.teamon5.livepick.notification.application.dto;

public record NotificationTestSendResult(
    int recipientCount, int tokenCount, int sentCount, int failedCount) {}
