package com.teamon5.livepick.notification.application.service;

import com.msa.common.core.page.PageResult;
import com.teamon5.livepick.notification.application.dto.NotificationTemplateRegisterCommand;
import com.teamon5.livepick.notification.application.dto.NotificationTemplateSearchQuery;
import com.teamon5.livepick.notification.domain.model.NotificationTemplate;

public interface NotificationTemplateService {

  NotificationTemplate register(String userRole, NotificationTemplateRegisterCommand command);

  PageResult<NotificationTemplate> search(String userRole, NotificationTemplateSearchQuery query);
}
