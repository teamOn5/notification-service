package com.teamon5.livepick.notification.infrastructure.client;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.messaging.FirebaseMessaging;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Base64;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnExpression("'${notification.fcm.credentials-base64:}' != ''")
public class FcmConfig {

  @Bean
  public FirebaseMessaging firebaseMessaging(
      @Value("${notification.fcm.credentials-base64}") String credentialsBase64)
      throws IOException {
    byte[] credentialsJson = Base64.getDecoder().decode(credentialsBase64);
    FirebaseOptions options = FirebaseOptions.builder()
        .setCredentials(GoogleCredentials.fromStream(new ByteArrayInputStream(credentialsJson)))
        .build();
    FirebaseApp app = FirebaseApp.getApps().isEmpty()
        ? FirebaseApp.initializeApp(options)
        : FirebaseApp.getInstance();
    return FirebaseMessaging.getInstance(app);
  }
}
