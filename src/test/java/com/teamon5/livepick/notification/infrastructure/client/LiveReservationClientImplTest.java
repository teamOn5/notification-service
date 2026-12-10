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

class LiveReservationClientImplTest {

  private final LiveReservationFeignClient feignClient = mock(LiveReservationFeignClient.class);
  private final LiveReservationClientImpl client = new LiveReservationClientImpl(feignClient);

  @Test
  void 예약자_UUID_목록을_반환한다() {
    UUID liveId = UUID.randomUUID();
    List<UUID> userIds = List.of(UUID.randomUUID(), UUID.randomUUID());
    given(feignClient.getReservedUsers(liveId))
        .willReturn(ResponseEntity.ok(new LiveReservedUsersResponse(liveId, userIds)));

    assertThat(client.findReservedUserIds(liveId)).isEqualTo(userIds);
  }

  @Test
  void 외부_서비스_호출이_실패하면_EXTERNAL_SERVICE_ERROR로_변환한다() {
    UUID liveId = UUID.randomUUID();
    given(feignClient.getReservedUsers(liveId)).willThrow(feignException());

    assertThatThrownBy(() -> client.findReservedUserIds(liveId))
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
