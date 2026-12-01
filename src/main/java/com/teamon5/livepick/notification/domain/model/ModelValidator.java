package com.teamon5.livepick.notification.domain.model;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.ErrorCode;
import com.teamon5.livepick.notification.domain.enums.ChannelType;
import com.teamon5.livepick.notification.domain.exception.NotificationErrorCode;

final class ModelValidator {

  private ModelValidator() {}

  static void requireNonNull(Object value, ErrorCode errorCode, String field) {
    if (value == null) {
      throw new BusinessException(errorCode, field + " 값이 없습니다.");
    }
  }

  static void requireNotBlank(String value, ErrorCode errorCode, String field) {
    if (value == null || value.isBlank()) {
      throw new BusinessException(errorCode, field + " 값이 비어 있습니다.");
    }
  }

  static void requireText(String value, int maxLength, ErrorCode errorCode, String field) {
    requireNotBlank(value, errorCode, field);
    checkMaxLength(value, maxLength, errorCode, field);
  }

  static void checkMaxLength(String value, int maxLength, ErrorCode errorCode, String field) {
    if (value != null && value.length() > maxLength) {
      throw new BusinessException(errorCode, field + " 길이는 " + maxLength + "자 이하여야 합니다.");
    }
  }

  static void requireDeliverableChannel(ChannelType channelType) {
    if (!channelType.isDeliverable()) {
      throw new BusinessException(
          NotificationErrorCode.UNSUPPORTED_CHANNEL_TYPE, channelType + " 채널은 발송 대상이 아닙니다.");
    }
  }
}
