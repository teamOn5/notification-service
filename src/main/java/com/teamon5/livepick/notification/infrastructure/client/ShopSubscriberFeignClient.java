package com.teamon5.livepick.notification.infrastructure.client;

import java.util.UUID;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "shop-service")
public interface ShopSubscriberFeignClient {

  @GetMapping("/internal/v1/shops/{shopId}/subscribers")
  ResponseEntity<ShopSubscribersResponse> getSubscribers(@PathVariable("shopId") UUID shopId);
}
