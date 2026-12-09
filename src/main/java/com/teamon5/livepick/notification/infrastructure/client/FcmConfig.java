package com.teamon5.livepick.notification.infrastructure.client;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.messaging.FirebaseMessaging;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnExpression("'${notification.fcm.credentials-path:}' != ''")
public class FcmConfig {

  @Bean
  public FirebaseMessaging firebaseMessaging(
      @Value("${notification.fcm.credentials-path}") String credentialsPath) throws IOException {
    try (InputStream credentials = Files.newInputStream(Path.of(credentialsPath))) {
      FirebaseOptions options = FirebaseOptions.builder()
          .setCredentials(GoogleCredentials.fromStream(credentials))
          .build();
      FirebaseApp app = FirebaseApp.getApps().isEmpty()
          ? FirebaseApp.initializeApp(options)
          : FirebaseApp.getInstance();
      return FirebaseMessaging.getInstance(app);
    }
  }
}
