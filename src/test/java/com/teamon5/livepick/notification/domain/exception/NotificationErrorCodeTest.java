package com.teamon5.livepick.notification.domain.exception;

import static org.assertj.core.api.Assertions.assertThatCode;

import com.msa.common.core.error.ErrorCodeValidator;
import org.junit.jupiter.api.Test;

class NotificationErrorCodeTest {

  @Test
  void 에러_코드는_형식과_상태값_규칙을_지킨다() {
    assertThatCode(() -> ErrorCodeValidator.validate(NotificationErrorCode.values()))
        .doesNotThrowAnyException();
  }
}
