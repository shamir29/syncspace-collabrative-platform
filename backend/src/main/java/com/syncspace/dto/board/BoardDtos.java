package com.syncspace.dto.board;
import com.syncspace.enums.CardPriority; import com.syncspace.enums.CardStatus;
import jakarta.validation.constraints.NotBlank;
import java.time.Instant;
public class BoardDtos {
 public record CreateCardRequest(@NotBlank String title,String description,CardStatus status,CardPriority priority,Long assigneeId,Integer position,Instant dueDate,Integer version){}
 public record UpdateCardRequest(@NotBlank String title,String description,CardStatus status,CardPriority priority,Long assigneeId,Integer position,Instant dueDate,Integer version){}
 public record MoveCardRequest(CardStatus status,Integer position,Integer version){}
 public record CardResponse(Long id,String title,String description,CardStatus status,CardPriority priority,Long assigneeId,String assigneeName,Long createdById,Integer position,Integer version,Instant dueDate,Instant createdAt,Instant updatedAt){}
 public record CommentRequest(@NotBlank String comment){}
 public record CommentResponse(Long id,Long cardId,Long userId,String authorName,String comment,Instant createdAt,Instant editedAt,Instant deletedAt){}
}
