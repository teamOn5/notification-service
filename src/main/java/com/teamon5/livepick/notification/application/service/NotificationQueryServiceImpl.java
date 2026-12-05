package com.teamon5.livepick.notification.application.service;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.CommonErrorCode;
import com.msa.common.core.page.CursorResult;
import com.teamon5.livepick.notification.application.dto.NotificationCursor;
import com.teamon5.livepick.notification.application.dto.NotificationListResult;
import com.teamon5.livepick.notification.application.dto.NotificationSearchQuery;
import com.teamon5.livepick.notification.domain.model.Notification;
import com.teamon5.livepick.notification.infrastructure.mysql.entity.NotificationEntity;
import com.teamon5.livepick.notification.infrastructure.mysql.mapper.NotificationEntityMapper;
import com.teamon5.livepick.notification.infrastructure.mysql.repository.NotificationJpaRepository;
import com.teamon5.livepick.notification.infrastructure.mysql.repository.NotificationSpecifications;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationQueryServiceImpl implements NotificationQueryService {

  private static final int LOOKBACK_DAYS = 30;
  private static final ZoneId SERVICE_ZONE = ZoneId.of("Asia/Seoul");
  private static final Sort ORDER = Sort.by(Sort.Direction.DESC, "createdAt", "notificationUuid");

  private final NotificationJpaRepository notificationJpaRepository;

  @Override
  @Transactional(readOnly = true)
  public NotificationListResult getNotifications(NotificationSearchQuery query) {
    requireLogin(query.userId());
    LocalDateTime since = LocalDateTime.now(SERVICE_ZONE).minusDays(LOOKBACK_DAYS);
    NotificationCursor cursor = query.cursor() == null
        ? null
        : NotificationCursor.decode(query.cursor());
    Specification<NotificationEntity> spec = NotificationSpecifications.search(
        query.userId(), since, query.category(), query.isRead(), cursor);

    List<Notification> rows = findPage(spec, query.size());
    boolean hasNext = rows.size() > query.size();
    List<Notification> content = hasNext ? rows.subList(0, query.size()) : rows;
    String nextCursor = hasNext
        ? NotificationCursor.from(content.get(content.size() - 1)).encode()
        : null;
    long unreadCount = countUnread(query.userId(), since);

    return new NotificationListResult(CursorResult.of(content, nextCursor), unreadCount);
  }

  private void requireLogin(UUID userId) {
    if (userId == null) {
      throw new BusinessException(CommonErrorCode.UNAUTHORIZED);
    }
  }

  // 한 장 더 조회해서 다음 페이지 존재 여부만 판단한다.
  private List<Notification> findPage(Specification<NotificationEntity> spec, int size) {
    int fetchSize = size + 1;
    return notificationJpaRepository.findBy(spec, q -> q.sortBy(ORDER).limit(fetchSize).all())
        .stream()
        .map(NotificationEntityMapper::toDomain)
        .toList();
  }

  private long countUnread(UUID userId, LocalDateTime since) {
    return notificationJpaRepository
        .countByRecipientIdAndReadFalseAndDeletedAtIsNullAndCreatedAtGreaterThanEqual(
            userId, since);
  }
}
