package com.teamon5.livepick.notification.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.notification.domain.enums.ChannelType;
import com.teamon5.livepick.notification.domain.enums.NotificationType;
import com.teamon5.livepick.notification.domain.exception.NotificationErrorCode;
import java.util.Map;
import org.junit.jupiter.api.Test;

class NotificationTemplateTest {

  @Test
  void 템플릿을_생성하면_UUID가_발급되고_요청한_활성_상태를_갖는다() {
    NotificationTemplate template =
        NotificationTemplate.create(
            NotificationType.LIVE_STARTED,
            ChannelType.IN_APP,
            "라이브 시작",
            "{{shopName}} 라이브가 시작됐어요.",
            true);

    assertThat(template.getId()).isNull();
    assertThat(template.getTemplateUuid()).isNotNull();
    assertThat(template.isActive()).isTrue();
    assertThat(template.getNotificationType()).isEqualTo(NotificationType.LIVE_STARTED);
    assertThat(template.getChannelType()).isEqualTo(ChannelType.IN_APP);
  }

  @Test
  void 비활성으로_생성하면_비활성_상태를_갖는다() {
    NotificationTemplate template =
        NotificationTemplate.create(
            NotificationType.LIVE_STARTED, ChannelType.PUSH, "제목", "내용", false);

    assertThat(template.isActive()).isFalse();
  }

  @Test
  void 제목_템플릿이_50자를_넘으면_예외() {
    String title = "가".repeat(51);

    assertThatThrownBy(
            () ->
                NotificationTemplate.create(
                    NotificationType.LIVE_STARTED, ChannelType.PUSH, title, "내용", true))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(NotificationErrorCode.INVALID_NOTIFICATION_TEMPLATE);
  }

  @Test
  void 내용_템플릿이_비어_있으면_예외() {
    assertThatThrownBy(
            () ->
                NotificationTemplate.create(
                    NotificationType.LIVE_STARTED, ChannelType.PUSH, "제목", " ", true))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(NotificationErrorCode.INVALID_NOTIFICATION_TEMPLATE);
  }

  @Test
  void 알림_타입이_없으면_예외() {
    assertThatThrownBy(
            () -> NotificationTemplate.create(null, ChannelType.PUSH, "제목", "내용", true))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(NotificationErrorCode.INVALID_NOTIFICATION_TEMPLATE);
  }

  @Test
  void 변수_형식이_닫히지_않으면_예외() {
    assertThatThrownBy(
            () ->
                NotificationTemplate.create(
                    NotificationType.LIVE_STARTED,
                    ChannelType.PUSH,
                    "제목",
                    "{{live_title} 시작",
                    true))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(NotificationErrorCode.INVALID_NOTIFICATION_TEMPLATE);
  }

  @Test
  void 변수명이_비어_있으면_예외() {
    assertThatThrownBy(
            () ->
                NotificationTemplate.create(
                    NotificationType.LIVE_STARTED, ChannelType.PUSH, "{{}} 제목", "내용", true))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(NotificationErrorCode.INVALID_NOTIFICATION_TEMPLATE);
  }

  @Test
  void 올바른_변수_형식이면_생성된다() {
    NotificationTemplate template =
        NotificationTemplate.create(
            NotificationType.LIVE_STARTED,
            ChannelType.PUSH,
            "{{live_title}} 시작",
            "{{live_title}} 라이브가 지금 시작됐어요",
            true);

    assertThat(template.getTitleTemplate()).isEqualTo("{{live_title}} 시작");
  }

  @Test
  void 제목과_사용_여부만_바꾸면_내용과_타입은_유지된다() {
    NotificationTemplate template =
        NotificationTemplate.create(
            NotificationType.LIVE_STARTED, ChannelType.PUSH, "제목", "{{live_title}} 시작", true);

    NotificationTemplate updated = template.update("새 제목", null, false);

    assertThat(updated.getTitleTemplate()).isEqualTo("새 제목");
    assertThat(updated.getContentTemplate()).isEqualTo("{{live_title}} 시작");
    assertThat(updated.isActive()).isFalse();
    assertThat(updated.getNotificationType()).isEqualTo(NotificationType.LIVE_STARTED);
    assertThat(updated.getChannelType()).isEqualTo(ChannelType.PUSH);
    assertThat(updated.getTemplateUuid()).isEqualTo(template.getTemplateUuid());
  }

  @Test
  void 변경할_항목이_없으면_예외() {
    NotificationTemplate template =
        NotificationTemplate.create(
            NotificationType.LIVE_STARTED, ChannelType.PUSH, "제목", "내용", true);

    assertThatThrownBy(() -> template.update(null, null, null))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(NotificationErrorCode.INVALID_NOTIFICATION_TEMPLATE);
  }

  @Test
  void 수정할_제목이_50자를_넘으면_예외() {
    NotificationTemplate template =
        NotificationTemplate.create(
            NotificationType.LIVE_STARTED, ChannelType.PUSH, "제목", "내용", true);

    assertThatThrownBy(() -> template.update("가".repeat(51), null, null))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(NotificationErrorCode.INVALID_NOTIFICATION_TEMPLATE);
  }

  @Test
  void 수정할_내용이_비어_있으면_예외() {
    NotificationTemplate template =
        NotificationTemplate.create(
            NotificationType.LIVE_STARTED, ChannelType.PUSH, "제목", "내용", true);

    assertThatThrownBy(() -> template.update(null, " ", null))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(NotificationErrorCode.INVALID_NOTIFICATION_TEMPLATE);
  }

  @Test
  void 변수_값을_넣어_제목과_내용을_렌더링한다() {
    NotificationTemplate template =
        NotificationTemplate.create(
            NotificationType.LIVE_STARTED,
            ChannelType.PUSH,
            "{{shop_name}} 라이브",
            "{{live_title}} 라이브가 지금 시작됐어요",
            true);

    assertThat(template.renderTitle(Map.of("shop_name", "테스트샵"))).isEqualTo("테스트샵 라이브");
    assertThat(template.renderContent(Map.of("live_title", "특가")))
        .isEqualTo("특가 라이브가 지금 시작됐어요");
  }

  @Test
  void 변수_값이_없으면_렌더링에서_예외() {
    NotificationTemplate template =
        NotificationTemplate.create(
            NotificationType.LIVE_STARTED, ChannelType.PUSH, "제목", "{{live_title}} 시작", true);

    assertThatThrownBy(() -> template.renderContent(Map.of()))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(NotificationErrorCode.NOTIFICATION_TEMPLATE_VARIABLE_MISSING);
  }

  @Test
  void 사용_중지된_템플릿은_발송_전_검사에서_예외() {
    NotificationTemplate template =
        NotificationTemplate.create(
            NotificationType.LIVE_STARTED, ChannelType.PUSH, "제목", "내용", false);

    assertThatThrownBy(template::requireActive)
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).getErrorCode())
        .isEqualTo(NotificationErrorCode.INACTIVE_NOTIFICATION_TEMPLATE);
  }
}
