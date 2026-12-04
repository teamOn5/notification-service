package com.teamon5.livepick.notification.application.service;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.CommonErrorCode;
import com.teamon5.livepick.notification.application.dto.ConsentResult;
import com.teamon5.livepick.notification.application.dto.NotificationSettingUpdateCommand;
import com.teamon5.livepick.notification.application.dto.NotificationSettingUpdateResult;
import com.teamon5.livepick.notification.domain.enums.ConsentType;
import com.teamon5.livepick.notification.domain.model.NotificationSetting;
import com.teamon5.livepick.notification.infrastructure.mysql.mapper.NotificationSettingEntityMapper;
import com.teamon5.livepick.notification.infrastructure.mysql.repository.NotificationSettingJpaRepository;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationSettingServiceImpl implements NotificationSettingService {

  private final NotificationSettingJpaRepository notificationSettingJpaRepository;

  @Override
  @Transactional
  public NotificationSetting get(UUID userId) {
    requireLogin(userId);
    return findOrCreateDefault(userId);
  }

  @Override
  @Transactional
  public NotificationSetting createDefault(UUID userId) {
    return save(NotificationSetting.create(userId));
  }

  @Override
  @Transactional
  public NotificationSettingUpdateResult update(
      UUID userId, NotificationSettingUpdateCommand command) {
    requireLogin(userId);
    NotificationSetting before = findOrCreateDefault(userId);
    LocalDateTime now = LocalDateTime.now();
    NotificationSetting changed = before.update(
        command.allEnabled(),
        command.benefitCouponEnabled(),
        command.shopEnabled(),
        command.liveEnabled(),
        command.nightEnabled(),
        now);
    NotificationSetting after = save(changed);
    return new NotificationSettingUpdateResult(after, consentResult(before, after, now));
  }

  private void requireLogin(UUID userId) {
    if (userId == null) {
      throw new BusinessException(CommonErrorCode.UNAUTHORIZED);
    }
  }

  private NotificationSetting findOrCreateDefault(UUID userId) {
    return notificationSettingJpaRepository.findByUserId(userId)
        .map(NotificationSettingEntityMapper::toDomain)
        .orElseGet(() -> createDefault(userId));
  }

  // updatedAt은 flush 시점에 채워지므로 saveAndFlush로 저장한다.
  private NotificationSetting save(NotificationSetting setting) {
    return NotificationSettingEntityMapper.toDomain(
        notificationSettingJpaRepository.saveAndFlush(
            NotificationSettingEntityMapper.toEntity(setting)));
  }

  // 한 요청에서 두 동의가 모두 바뀌면 광고성(MARKETING) 결과를 우선 안내한다.
  private ConsentResult consentResult(
      NotificationSetting before, NotificationSetting after, LocalDateTime now) {
    if (before.isBenefitCouponEnabled() != after.isBenefitCouponEnabled()) {
      return new ConsentResult(ConsentType.MARKETING, after.isBenefitCouponEnabled(), now);
    }
    if (before.isNightEnabled() != after.isNightEnabled()) {
      return new ConsentResult(ConsentType.NIGHT, after.isNightEnabled(), now);
    }
    return null;
  }
}
