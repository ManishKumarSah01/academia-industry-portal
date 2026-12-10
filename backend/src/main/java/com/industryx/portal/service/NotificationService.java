package com.industryx.portal.service;

import com.industryx.portal.dto.response.NotificationResponse;
import com.industryx.portal.entity.User;
import com.industryx.portal.enums.NotificationType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface NotificationService {
    void createNotification(User user, String title, String message, NotificationType type, String actionUrl);
    Page<NotificationResponse> getNotificationsForUser(Long userId, Pageable pageable);
    long getUnreadCount(Long userId);
    void markAllRead(Long userId);
    void markRead(Long notificationId);
}
