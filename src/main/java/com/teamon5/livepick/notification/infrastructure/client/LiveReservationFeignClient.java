package com.teamon5.livepick.notification.infrastructure.client;

import java.util.UUID;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "live-service")
public interface LiveReservationFeignClient {

  @GetMapping("/internal/v1/lives/{liveId}/reservations")
  ResponseEntity<LiveReservedUsersResponse> getReservedUsers(@PathVariable("liveId") UUID liveId);
}
