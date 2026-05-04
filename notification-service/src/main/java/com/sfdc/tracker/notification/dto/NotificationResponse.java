package com.sfdc.tracker.notification.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResponse {
    private UUID id;
    private String userId;
    private String type;
    private String title;
    private String message;
    private String status;
    private String referenceId;
    private LocalDateTime createdAt;
}
