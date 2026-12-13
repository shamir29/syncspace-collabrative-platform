package com.syncspace.controller;
import com.syncspace.dto.ApiResponse;
import com.syncspace.dto.board.BoardDtos.*;
import com.syncspace.dto.chat.ChatDtos.*;
import com.syncspace.entity.ActivityLog; import com.syncspace.entity.User;
import com.syncspace.service.CollaborationService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/v1")
public class CollaborationController {
 private final CollaborationService service;
 public CollaborationController(CollaborationService service){this.service=service;}
 @GetMapping("/workspaces/{id}/cards") public ApiResponse<List<CardResponse>> cards(@AuthenticationPrincipal User u,@PathVariable Long id,@RequestParam(required=false) String search,@RequestParam(required=false) com.syncspace.enums.CardStatus status,@RequestParam(required=false) com.syncspace.enums.CardPriority priority,@RequestParam(required=false) Long assigneeId){return ApiResponse.ok(service.cards(u,id,search,status,priority,assigneeId));}
 @PostMapping("/workspaces/{id}/cards") public ApiResponse<CardResponse> create(@AuthenticationPrincipal User u,@PathVariable Long id,@Valid @RequestBody CreateCardRequest r){return ApiResponse.ok("Card created",service.createCard(u,id,r));}
 @PutMapping("/workspaces/{id}/cards/{cardId}") public ApiResponse<CardResponse> update(@AuthenticationPrincipal User u,@PathVariable Long id,@PathVariable Long cardId,@Valid @RequestBody UpdateCardRequest r){return ApiResponse.ok(service.updateCard(u,id,cardId,r));}
 @PatchMapping("/workspaces/{id}/cards/{cardId}/move") public ApiResponse<CardResponse> move(@AuthenticationPrincipal User u,@PathVariable Long id,@PathVariable Long cardId,@Valid @RequestBody MoveCardRequest r){return ApiResponse.ok(service.moveCard(u,id,cardId,r));}
 @DeleteMapping("/workspaces/{id}/cards/{cardId}") public ApiResponse<Void> delete(@AuthenticationPrincipal User u,@PathVariable Long id,@PathVariable Long cardId){service.deleteCard(u,id,cardId);return ApiResponse.ok("Card deleted",null);}
 @GetMapping("/cards/{cardId}/comments") public ApiResponse<List<CommentResponse>> comments(@AuthenticationPrincipal User u,@PathVariable Long cardId){return ApiResponse.ok(service.comments(u,cardId));}
 @PostMapping("/cards/{cardId}/comments") public ApiResponse<CommentResponse> comment(@AuthenticationPrincipal User u,@PathVariable Long cardId,@Valid @RequestBody CommentRequest r){return ApiResponse.ok("Comment added",service.addComment(u,cardId,r));}
 @PatchMapping("/cards/{cardId}/comments/{commentId}") public ApiResponse<CommentResponse> updateComment(@AuthenticationPrincipal User u,@PathVariable Long cardId,@PathVariable Long commentId,@Valid @RequestBody CommentRequest r){return ApiResponse.ok("Comment updated",service.updateComment(u,cardId,commentId,r));}
 @DeleteMapping("/cards/{cardId}/comments/{commentId}") public ApiResponse<Void> deleteComment(@AuthenticationPrincipal User u,@PathVariable Long cardId,@PathVariable Long commentId){service.deleteComment(u,cardId,commentId);return ApiResponse.ok("Comment deleted",null);}
 @GetMapping("/workspaces/{id}/messages") public ApiResponse<List<MessageResponse>> chat(@AuthenticationPrincipal User u,@PathVariable Long id,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="100") int size){return ApiResponse.ok(page==0&&size==100?service.chat(u,id):service.chatPage(u,id,page,size));}
 @PostMapping("/workspaces/{id}/messages") public ApiResponse<MessageResponse> sendChat(@AuthenticationPrincipal User u,@PathVariable Long id,@Valid @RequestBody com.syncspace.dto.chat.ChatDtos.SendRequest r){return ApiResponse.ok("Message sent",service.sendChat(u,id,r));}
 @PatchMapping("/workspaces/{id}/messages/{messageId}") public ApiResponse<MessageResponse> updateChat(@AuthenticationPrincipal User u,@PathVariable Long id,@PathVariable Long messageId,@Valid @RequestBody com.syncspace.dto.chat.ChatDtos.UpdateRequest r){return ApiResponse.ok("Message updated",service.updateChat(u,id,messageId,r));}
 @DeleteMapping("/workspaces/{id}/messages/{messageId}") public ApiResponse<Void> deleteChat(@AuthenticationPrincipal User u,@PathVariable Long id,@PathVariable Long messageId){service.deleteChat(u,id,messageId);return ApiResponse.ok("Message deleted",null);}
 @PostMapping("/workspaces/{id}/messages/{messageId}/read") public ApiResponse<List<com.syncspace.dto.chat.ChatDtos.ReadReceiptResponse>> readMessage(@AuthenticationPrincipal User u,@PathVariable Long id,@PathVariable Long messageId){return ApiResponse.ok(service.markRead(u,id,messageId));}
 @GetMapping("/workspaces/{id}/messages/{messageId}/receipts") public ApiResponse<List<com.syncspace.dto.chat.ChatDtos.ReadReceiptResponse>> receipts(@AuthenticationPrincipal User u,@PathVariable Long id,@PathVariable Long messageId){return ApiResponse.ok(service.receipts(u,id,messageId));}
 @GetMapping("/workspaces/{id}/messages/unread-count") public ApiResponse<Map<String,Long>> unreadMessages(@AuthenticationPrincipal User u,@PathVariable Long id){return ApiResponse.ok(Map.of("unreadCount",service.unreadMessages(u,id)));}
 @GetMapping("/workspaces/{id}/activity") public ApiResponse<List<Map<String,Object>>> activity(@AuthenticationPrincipal User u,@PathVariable Long id){return ApiResponse.ok(service.activity(u,id));}
}
