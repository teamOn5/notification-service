package com.teamon5.livepick.notification.application.service;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.CommonErrorCode;
import com.teamon5.livepick.notification.application.dto.NotificationTokenRegisterResult;
import com.teamon5.livepick.notification.domain.enums.ChannelType;
import com.teamon5.livepick.notification.domain.enums.TokenStatus;
import com.teamon5.livepick.notification.domain.exception.NotificationErrorCode;
import com.teamon5.livepick.notification.domain.model.NotificationToken;
import com.teamon5.livepick.notification.infrastructure.mysql.entity.NotificationTokenEntity;
import com.teamon5.livepick.notification.infrastructure.mysql.mapper.NotificationTokenEntityMapper;
import com.teamon5.livepick.notification.infrastructure.mysql.repository.NotificationTokenJpaRepository;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationTokenServiceImpl implements NotificationTokenService {

  private final NotificationTokenJpaRepository notificationTokenJpaRepository;

  @Override
  @Transactional
  public NotificationTokenRegisterResult register(UUID userId, String token, String deviceName) {
    requireLogin(userId);
    Optional<NotificationTokenEntity> existing = notificationTokenJpaRepository.findByToken(token);
    if (existing.isEmpty()) {
      NotificationToken created =
          NotificationToken.create(userId, ChannelType.PUSH, token, deviceName);
      return new NotificationTokenRegisterResult(save(created), true);
    }
    NotificationToken reactivated = NotificationTokenEntityMapper.toDomain(existing.get())
        .reactivate(userId, deviceName);
    return new NotificationTokenRegisterResult(save(reactivated), false);
  }

  @Override
  @Transactional(readOnly = true)
  public List<NotificationToken> getTokens(UUID userId) {
    requireLogin(userId);
    return notificationTokenJpaRepository.findAllByUserIdOrderByIdAsc(userId).stream()
        .map(NotificationTokenEntityMapper::toDomain)
        .toList();
  }

  @Override
  @Transactional(readOnly = true)
  public List<NotificationToken> getActivePushTokens(Collection<UUID> userIds) {
    if (userIds.isEmpty()) {
      return List.of();
    }
    return notificationTokenJpaRepository
        .findAllByUserIdInAndChannelTypeAndStatus(userIds, ChannelType.PUSH, TokenStatus.ACTIVE)
        .stream()
        .map(NotificationTokenEntityMapper::toDomain)
        .toList();
  }

  @Override
  @Transactional
  public void deactivate(UUID userId, UUID tokenId) {
    NotificationToken token = findOwned(userId, tokenId);
    save(token.deactivate());
  }

  @Override
  @Transactional
  public void activate(UUID userId, UUID tokenId) {
    NotificationToken token = findOwned(userId, tokenId);
    save(token.activate());
  }

  @Override
  @Transactional
  public void delete(UUID userId, UUID tokenId) {
    NotificationToken token = findOwned(userId, tokenId);
    token.requireDeletable();
    notificationTokenJpaRepository.deleteByUuid(tokenId);
  }

  private void requireLogin(UUID userId) {
    if (userId == null) {
      throw new BusinessException(CommonErrorCode.UNAUTHORIZED);
    }
  }

  private NotificationToken findOwned(UUID userId, UUID tokenId) {
    requireLogin(userId);
    NotificationToken token = notificationTokenJpaRepository.findByUuid(tokenId)
        .map(NotificationTokenEntityMapper::toDomain)
        .orElseThrow(
            () -> new BusinessException(NotificationErrorCode.NOTIFICATION_TOKEN_NOT_FOUND));
    token.requireOwnedBy(userId);
    return token;
  }

  // updatedAt은 flush 시점에 채워지므로 saveAndFlush로 저장한다.
  // 같은 토큰이 동시에 신규 등록되면 unique 제약에서 막히므로 500 대신 409로 응답한다.
  private NotificationToken save(NotificationToken token) {
    try {
      return NotificationTokenEntityMapper.toDomain(
          notificationTokenJpaRepository.saveAndFlush(
              NotificationTokenEntityMapper.toEntity(token)));
    } catch (DataIntegrityViolationException e) {
      throw new BusinessException(CommonErrorCode.CONFLICT, e);
    }
  }
}
