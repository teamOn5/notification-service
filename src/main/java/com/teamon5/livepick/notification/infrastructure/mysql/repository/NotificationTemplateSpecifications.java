package com.teamon5.livepick.notification.infrastructure.mysql.repository;

import com.teamon5.livepick.notification.domain.enums.ChannelType;
import com.teamon5.livepick.notification.domain.enums.NotificationType;
import com.teamon5.livepick.notification.infrastructure.mysql.entity.NotificationTemplateEntity;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;

public final class NotificationTemplateSpecifications {

  private NotificationTemplateSpecifications() {}

  public static Specification<NotificationTemplateEntity> search(
      NotificationType notificationType, ChannelType channelType, Boolean isActive) {
    return (root, query, cb) -> {
      List<Predicate> predicates = new ArrayList<>();
      if (notificationType != null) {
        predicates.add(cb.equal(root.get("notificationType"), notificationType));
      }
      if (channelType != null) {
        predicates.add(cb.equal(root.get("channelType"), channelType));
      }
      if (isActive != null) {
        predicates.add(cb.equal(root.get("active"), isActive));
      }
      return cb.and(predicates.toArray(Predicate[]::new));
    };
  }
}
