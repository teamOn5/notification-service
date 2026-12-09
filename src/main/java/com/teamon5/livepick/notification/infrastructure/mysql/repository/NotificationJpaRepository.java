package com.teamon5.livepick.notification.infrastructure.mysql.repository;

import com.teamon5.livepick.notification.domain.enums.NotificationCategory;
import com.teamon5.livepick.notification.infrastructure.mysql.entity.NotificationEntity;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface NotificationJpaRepository
    extends JpaRepository<NotificationEntity, Long>, JpaSpecificationExecutor<NotificationEntity> {

  long countByRecipientIdAndReadFalseAndDeletedAtIsNullAndCreatedAtGreaterThanEqual(
      UUID recipientId, LocalDateTime since);

  Optional<NotificationEntity> findByNotificationUuidAndRecipientIdAndDeletedAtIsNull(
      UUID notificationUuid, UUID recipientId);

  // 이미 읽은 알림은 조건에서 제외해서 read_at이 처음 읽은 시각으로 유지되게 한다.
  @Modifying
  @Query("update NotificationEntity n set n.read = true, n.readAt = :readAt "
      + "where n.recipientId = :recipientId and n.read = false and n.deletedAt is null "
      + "and (:category is null or n.category = :category)")
  int markAllRead(
      @Param("recipientId") UUID recipientId,
      @Param("readAt") LocalDateTime readAt,
      @Param("category") NotificationCategory category);

  @Modifying
  @Query("update NotificationEntity n set n.deletedAt = :deletedAt "
      + "where n.recipientId = :recipientId and n.read = true and n.deletedAt is null")
  int softDeleteRead(
      @Param("recipientId") UUID recipientId,
      @Param("deletedAt") LocalDateTime deletedAt);

  @Modifying
  @Query("update NotificationEntity n set n.deletedAt = :deletedAt "
      + "where n.recipientId = :recipientId and n.category = :category "
      + "and n.read = true and n.deletedAt is null")
  int softDeleteReadByCategory(
      @Param("recipientId") UUID recipientId,
      @Param("category") NotificationCategory category,
      @Param("deletedAt") LocalDateTime deletedAt);
}
