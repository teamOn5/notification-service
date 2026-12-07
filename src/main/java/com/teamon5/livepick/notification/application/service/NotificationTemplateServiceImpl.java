package com.teamon5.livepick.notification.application.service;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.type.UserRole;
import com.teamon5.livepick.notification.application.dto.NotificationTemplateRegisterCommand;
import com.teamon5.livepick.notification.domain.exception.NotificationErrorCode;
import com.teamon5.livepick.notification.domain.model.NotificationTemplate;
import com.teamon5.livepick.notification.infrastructure.mysql.mapper.NotificationTemplateEntityMapper;
import com.teamon5.livepick.notification.infrastructure.mysql.repository.NotificationTemplateJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationTemplateServiceImpl implements NotificationTemplateService {

  private final NotificationTemplateJpaRepository notificationTemplateJpaRepository;

  @Override
  @Transactional
  public NotificationTemplate register(
      String userRole, NotificationTemplateRegisterCommand command) {
    requireAdmin(userRole);
    NotificationTemplate template =
        NotificationTemplate.create(
            command.notificationType(),
            command.channelType(),
            command.titleTemplate(),
            command.contentTemplate(),
            command.active());
    return save(template);
  }

  private void requireAdmin(String userRole) {
    if (!UserRole.MANAGER.name().equals(userRole)) {
      throw new BusinessException(NotificationErrorCode.NOTIFICATION_TEMPLATE_FORBIDDEN);
    }
  }

  // 같은 알림 타입·채널 조합은 unique 제약에서 막히므로 500 대신 409로 응답한다.
  private NotificationTemplate save(NotificationTemplate template) {
    try {
      return NotificationTemplateEntityMapper.toDomain(
          notificationTemplateJpaRepository.saveAndFlush(
              NotificationTemplateEntityMapper.toEntity(template)));
    } catch (DataIntegrityViolationException e) {
      throw new BusinessException(NotificationErrorCode.DUPLICATE_NOTIFICATION_TEMPLATE, e);
    }
  }
}
