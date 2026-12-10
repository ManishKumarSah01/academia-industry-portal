package com.industryx.portal.dto.response;

import com.industryx.portal.enums.NotificationType;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class NotificationResponse {
    private Long id;
    private String title;
    private String message;
    private NotificationType type;
    private Boolean read;
    private String actionUrl;
    private LocalDateTime createdAt;
}
