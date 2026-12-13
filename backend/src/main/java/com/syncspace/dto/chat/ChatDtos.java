package com.syncspace.dto.chat;
import jakarta.validation.constraints.NotBlank;
import java.time.Instant;
public class ChatDtos {
 public record SendRequest(@NotBlank String message,Long replyToId){}
 public record UpdateRequest(@NotBlank String message){}
 public record MessageResponse(Long id,Long senderId,String senderName,String senderAvatar,String message,Instant createdAt,Instant editedAt,Instant deletedAt,Long replyToId){}
 public record ReadReceiptResponse(Long messageId,Long userId,String fullName,Instant readAt){}
}
