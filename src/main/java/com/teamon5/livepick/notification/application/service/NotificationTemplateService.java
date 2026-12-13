package com.teamon5.livepick.notification.application.service;

import com.msa.common.core.page.PageResult;
import com.teamon5.livepick.notification.application.dto.NotificationTemplateRegisterCommand;
import com.teamon5.livepick.notification.application.dto.NotificationTemplateSearchQuery;
import com.teamon5.livepick.notification.application.dto.NotificationTemplateUpdateCommand;
import com.teamon5.livepick.notification.domain.enums.NotificationType;
import com.teamon5.livepick.notification.domain.model.NotificationTemplate;
import java.util.UUID;

public interface NotificationTemplateService {

  NotificationTemplate register(NotificationTemplateRegisterCommand command);

  PageResult<NotificationTemplate> search(NotificationTemplateSearchQuery query);

  NotificationTemplate update(UUID templateId, NotificationTemplateUpdateCommand command);

  NotificationTemplate findByUuid(UUID templateUuid);

  NotificationTemplate findActivePushTemplate(NotificationType notificationType);
}
