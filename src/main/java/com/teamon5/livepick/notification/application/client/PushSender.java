package com.teamon5.livepick.notification.application.client;

import com.teamon5.livepick.notification.application.dto.PushSendResult;

public interface PushSender {

  PushSendResult send(String token, String title, String content);
}
