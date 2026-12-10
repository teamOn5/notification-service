package com.teamon5.livepick.notification.infrastructure.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.CommonErrorCode;
import feign.FeignException;
import feign.Request;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

class ShopSubscriberClientImplTest {

  private final ShopSubscriberFeignClient feignClient = mock(ShopSubscriberFeignClient.class);
  private final ShopSubscriberClientImpl client = new ShopSubscriberClientImpl(feignClient);

  @Test
  void 구독자_UUID_목록을_반환한다() {
    UUID shopId = UUID.randomUUID();
    List<UUID> userIds = List.of(UUID.randomUUID());
    given(feignClient.getSubscribers(shopId))
        .willReturn(ResponseEntity.ok(new ShopSubscribersResponse(shopId, userIds)));

    assertThat(client.findSubscriberUserIds(shopId)).isEqualTo(userIds);
  }

  @Test
  void 외부_서비스_호출이_실패하면_EXTERNAL_SERVICE_ERROR로_변환한다() {
    UUID shopId = UUID.randomUUID();
    given(feignClient.getSubscribers(shopId)).willThrow(feignException());

    assertThatThrownBy(() -> client.findSubscriberUserIds(shopId))
        .isInstanceOf(BusinessException.class)
        .extracting("errorCode")
        .isEqualTo(CommonErrorCode.EXTERNAL_SERVICE_ERROR);
  }

  private static FeignException feignException() {
    Request request = Request.create(Request.HttpMethod.GET, "/", Map.of(),
        null, StandardCharsets.UTF_8, null);
    return new FeignException.InternalServerError("error", request, null, null);
  }
}
