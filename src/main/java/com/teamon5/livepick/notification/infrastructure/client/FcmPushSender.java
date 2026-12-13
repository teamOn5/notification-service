package com.teamon5.livepick.notification.infrastructure.client;

import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.MessagingErrorCode;
import com.teamon5.livepick.notification.application.client.PushSender;
import com.teamon5.livepick.notification.application.dto.PushSendResult;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class FcmPushSender implements PushSender {

  private final ObjectProvider<FirebaseMessaging> firebaseMessaging;

  @Override
  public PushSendResult send(String token, String title, String content) {
    FirebaseMessaging messaging = firebaseMessaging.getIfAvailable();
    if (messaging == null) {
      return PushSendResult.failed("FCM 설정이 없습니다.");
    }
    Message message = Message.builder()
        .setToken(token)
        .setNotification(
            com.google.firebase.messaging.Notification.builder()
                .setTitle(title)
                .setBody(content)
                .build())
        .build();
    try {
      messaging.send(message);
      return PushSendResult.sent();
    } catch (FirebaseMessagingException e) {
      MessagingErrorCode code = e.getMessagingErrorCode();
      return PushSendResult.failed(code == null ? e.getMessage() : code.name());
    }
  }
}
