package com.teamon5.livepick.notification.infrastructure.client;

import static org.assertj.core.api.Assertions.assertThat;

import com.google.firebase.messaging.FirebaseMessaging;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

class FcmConfigTest {

  private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
      .withUserConfiguration(FcmConfig.class);

  @Test
  void credentials_base64_값이_없으면_FirebaseMessaging_빈을_만들지_않는다() {
    contextRunner
        .withPropertyValues("notification.fcm.credentials-base64=")
        .run(context -> assertThat(context).doesNotHaveBean(FirebaseMessaging.class));
  }

  @Test
  void credentials_base64_속성이_없으면_FirebaseMessaging_빈을_만들지_않는다() {
    contextRunner
        .run(context -> assertThat(context).doesNotHaveBean(FirebaseMessaging.class));
  }

  @Test
  void base64가_아닌_값이면_컨텍스트_기동이_실패한다() {
    contextRunner
        .withPropertyValues("notification.fcm.credentials-base64=!!!not-base64!!!")
        .run(context -> assertThat(context).hasFailed());
  }
}
