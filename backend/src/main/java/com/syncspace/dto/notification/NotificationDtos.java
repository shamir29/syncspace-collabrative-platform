package com.syncspace.dto.notification;
import java.time.Instant;
public class NotificationDtos {
 public record NotificationResponse(Long id,String type,String title,String message,Long workspaceId,Instant readAt,Instant createdAt){}
 public record NotificationList(ListResponse ignored) {}
}
