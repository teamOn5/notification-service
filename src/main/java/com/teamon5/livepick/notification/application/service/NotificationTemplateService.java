package com.teamon5.livepick.notification.application.service;

import com.teamon5.livepick.notification.application.dto.NotificationTemplateRegisterCommand;
import com.teamon5.livepick.notification.domain.model.NotificationTemplate;

public interface NotificationTemplateService {

  NotificationTemplate register(String userRole, NotificationTemplateRegisterCommand command);
}
