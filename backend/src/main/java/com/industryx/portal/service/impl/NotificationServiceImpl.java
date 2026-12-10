package com.industryx.portal.service.impl;

import com.industryx.portal.dto.response.NotificationResponse;
import com.industryx.portal.entity.Notification;
import com.industryx.portal.entity.User;
import com.industryx.portal.enums.NotificationType;
import com.industryx.portal.exception.ResourceNotFoundException;
import com.industryx.portal.repository.NotificationRepository;
import com.industryx.portal.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;

    @Override
    @Transactional
    public void createNotification(User user, String title, String message,
                                   NotificationType type, String actionUrl) {
        Notification notification = Notification.builder()
            .user(user)
            .title(title)
            .message(message)
            .type(type)
            .actionUrl(actionUrl)
            .read(false)
            .build();
        notificationRepository.save(notification);
    }

    @Override
    public Page<NotificationResponse> getNotificationsForUser(Long userId, Pageable pageable) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable)
            .map(this::toResponse);
    }

    @Override
    public long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndReadFalse(userId);
    }

    @Override
    @Transactional
    public void markAllRead(Long userId) {
        notificationRepository.markAllReadByUserId(userId);
    }

    @Override
    @Transactional
    public void markRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
            .orElseThrow(() -> new ResourceNotFoundException("Notification", notificationId));
        notification.setRead(true);
        notificationRepository.save(notification);
    }

    private NotificationResponse toResponse(Notification n) {
        NotificationResponse r = new NotificationResponse();
        r.setId(n.getId());
        r.setTitle(n.getTitle());
        r.setMessage(n.getMessage());
        r.setType(n.getType());
        r.setRead(n.getRead());
        r.setActionUrl(n.getActionUrl());
        r.setCreatedAt(n.getCreatedAt());
        return r;
    }
}
