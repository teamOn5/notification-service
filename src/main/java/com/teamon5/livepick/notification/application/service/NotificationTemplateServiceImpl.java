package com.teamon5.livepick.notification.application.service;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.CommonErrorCode;
import com.msa.common.core.page.PageConstants;
import com.msa.common.core.page.PageResult;
import com.msa.common.core.type.UserRole;
import com.teamon5.livepick.notification.application.dto.NotificationTemplateRegisterCommand;
import com.teamon5.livepick.notification.application.dto.NotificationTemplateSearchQuery;
import com.teamon5.livepick.notification.application.dto.NotificationTemplateUpdateCommand;
import com.teamon5.livepick.notification.domain.enums.ChannelType;
import com.teamon5.livepick.notification.domain.enums.NotificationType;
import com.teamon5.livepick.notification.domain.exception.NotificationErrorCode;
import com.teamon5.livepick.notification.domain.model.NotificationTemplate;
import com.teamon5.livepick.notification.infrastructure.mysql.entity.NotificationTemplateEntity;
import com.teamon5.livepick.notification.infrastructure.mysql.mapper.NotificationTemplateEntityMapper;
import com.teamon5.livepick.notification.infrastructure.mysql.repository.NotificationTemplateJpaRepository;
import com.teamon5.livepick.notification.infrastructure.mysql.repository.NotificationTemplateSpecifications;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationTemplateServiceImpl implements NotificationTemplateService {

  private static final Sort ORDER = Sort.by(Sort.Direction.DESC, "createdAt", "id");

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

  @Override
  @Transactional(readOnly = true)
  public PageResult<NotificationTemplate> search(
      String userRole, NotificationTemplateSearchQuery query) {
    requireAdmin(userRole);
    requireValidPaging(query);
    Specification<NotificationTemplateEntity> spec =
        NotificationTemplateSpecifications.search(
            query.notificationType(), query.channelType(), query.isActive());
    Page<NotificationTemplate> page =
        notificationTemplateJpaRepository
            .findAll(spec, PageRequest.of(query.page(), query.size(), ORDER))
            .map(NotificationTemplateEntityMapper::toDomain);
    return PageResult.of(
        page.getContent(), query.page(), query.size(), page.getTotalElements());
  }

  @Override
  @Transactional
  public NotificationTemplate update(
      String userRole, UUID templateId, NotificationTemplateUpdateCommand command) {
    requireAdmin(userRole);
    requireNoTypeOrChannelChange(command);
    NotificationTemplate template =
        notificationTemplateJpaRepository
            .findByTemplateUuid(templateId)
            .map(NotificationTemplateEntityMapper::toDomain)
            .orElseThrow(
                () -> new BusinessException(NotificationErrorCode.NOTIFICATION_TEMPLATE_NOT_FOUND));
    return save(
        template.update(command.titleTemplate(), command.contentTemplate(), command.active()));
  }

  @Override
  @Transactional(readOnly = true)
  public NotificationTemplate findByUuid(UUID templateUuid) {
    return notificationTemplateJpaRepository
        .findByTemplateUuid(templateUuid)
        .map(NotificationTemplateEntityMapper::toDomain)
        .orElseThrow(
            () -> new BusinessException(NotificationErrorCode.NOTIFICATION_TEMPLATE_NOT_FOUND));
  }

  @Override
  @Transactional(readOnly = true)
  public NotificationTemplate findActivePushTemplate(NotificationType notificationType) {
    return notificationTemplateJpaRepository
        .findByNotificationTypeAndChannelTypeAndActiveTrue(notificationType, ChannelType.PUSH)
        .map(NotificationTemplateEntityMapper::toDomain)
        .orElseThrow(
            () -> new BusinessException(NotificationErrorCode.NOTIFICATION_TEMPLATE_NOT_FOUND));
  }

  private void requireAdmin(String userRole) {
    if (!UserRole.MANAGER.name().equals(userRole)) {
      throw new BusinessException(NotificationErrorCode.NOTIFICATION_TEMPLATE_FORBIDDEN);
    }
  }

  private void requireNoTypeOrChannelChange(NotificationTemplateUpdateCommand command) {
    if (command.notificationType() != null || command.channelType() != null) {
      throw new BusinessException(
          NotificationErrorCode.IMMUTABLE_NOTIFICATION_TEMPLATE_TYPE_CHANNEL);
    }
  }

  // PageRequest가 먼저 던지는 IllegalArgumentException 대신 공통 입력 오류(400)로 응답한다.
  private void requireValidPaging(NotificationTemplateSearchQuery query) {
    if (query.page() < 0 || query.size() <= 0 || query.size() > PageConstants.MAX_SIZE) {
      throw new BusinessException(CommonErrorCode.INVALID_INPUT);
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
