package com.teamon5.livepick.notification.infrastructure.client;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.CommonErrorCode;
import com.teamon5.livepick.notification.application.client.ShopSubscriberClient;
import feign.FeignException;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ShopSubscriberClientImpl implements ShopSubscriberClient {

  private final ShopSubscriberFeignClient shopSubscriberFeignClient;

  @Override
  public List<UUID> findSubscriberUserIds(UUID shopId) {
    try {
      return shopSubscriberFeignClient.getSubscribers(shopId).getBody().userIds();
    } catch (FeignException e) {
      throw new BusinessException(CommonErrorCode.EXTERNAL_SERVICE_ERROR, e);
    }
  }
}
