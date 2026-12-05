package com.teamon5.livepick.notification.domain.enums;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.notification.domain.exception.NotificationErrorCode;

public enum NotificationCategory {
  ORDER,
  PAYMENT,
  DELIVERY,
  INQUIRY,
  LIVE,
  SHOP,
  BENEFIT_COUPON,
  SELLER;

  public static NotificationCategory from(String value) {
    for (NotificationCategory category : values()) {
      if (category.name().equals(value)) {
        return category;
      }
    }
    throw new BusinessException(NotificationErrorCode.UNSUPPORTED_CATEGORY, value);
  }
}
