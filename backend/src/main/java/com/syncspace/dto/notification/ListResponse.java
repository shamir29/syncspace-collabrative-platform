package com.syncspace.dto.notification;
import java.util.List;
public record ListResponse(List<NotificationDtos.NotificationResponse> items,long unreadCount){}
