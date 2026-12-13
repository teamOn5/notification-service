package com.teamon5.livepick.notification.infrastructure.client;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.CommonErrorCode;
import com.teamon5.livepick.notification.application.client.LiveReservationClient;
import feign.FeignException;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LiveReservationClientImpl implements LiveReservationClient {

  private final LiveReservationFeignClient liveReservationFeignClient;

  @Override
  public List<UUID> findReservedUserIds(UUID liveId) {
    try {
      return liveReservationFeignClient.getReservedUsers(liveId).getBody().userIds();
    } catch (FeignException e) {
      throw new BusinessException(CommonErrorCode.EXTERNAL_SERVICE_ERROR, e);
    }
  }
}
