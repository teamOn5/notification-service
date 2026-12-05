package com.teamon5.livepick.notification.infrastructure.mysql.repository;

import com.teamon5.livepick.notification.application.dto.NotificationCursor;
import com.teamon5.livepick.notification.domain.enums.NotificationCategory;
import com.teamon5.livepick.notification.infrastructure.mysql.entity.NotificationEntity;
import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;

public final class NotificationSpecifications {

  private NotificationSpecifications() {}

  public static Specification<NotificationEntity> search(
      UUID recipientId,
      LocalDateTime since,
      NotificationCategory category,
      Boolean isRead,
      NotificationCursor cursor) {
    Specification<NotificationEntity> spec = (root, query, cb) -> cb.and(
        cb.equal(root.get("recipientId"), recipientId),
        cb.isNull(root.get("deletedAt")),
        cb.greaterThanOrEqualTo(root.<LocalDateTime>get("createdAt"), since));

    if (category != null) {
      spec = spec.and((root, query, cb) -> cb.equal(root.get("category"), category));
    }
    if (Boolean.FALSE.equals(isRead)) {
      spec = spec.and((root, query, cb) -> cb.isFalse(root.get("read")));
    }
    if (cursor != null) {
      spec = spec.and((root, query, cb) -> cb.or(
          cb.lessThan(root.<LocalDateTime>get("createdAt"), cursor.createdAt()),
          cb.and(
              cb.equal(root.get("createdAt"), cursor.createdAt()),
              cb.lessThan(root.<UUID>get("notificationUuid"), cursor.notificationUuid()))));
    }
    return spec;
  }
}
