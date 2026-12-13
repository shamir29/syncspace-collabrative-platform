package com.syncspace.controller;
import com.syncspace.dto.ApiResponse;
import com.syncspace.dto.notification.*;
import com.syncspace.entity.*;
import com.syncspace.repository.NotificationRepository;
import com.syncspace.exception.ApiException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.List;
@RestController @RequestMapping("/api/v1/notifications")
public class NotificationController {
 private final NotificationRepository repo;
 public NotificationController(NotificationRepository repo){this.repo=repo;}
 @GetMapping public ApiResponse<ListResponse> list(@AuthenticationPrincipal User u){
  List<NotificationDtos.NotificationResponse> items=repo.findByRecipientIdOrderByCreatedAtDesc(u.getId()).stream().map(n->new NotificationDtos.NotificationResponse(n.getId(),n.getType(),n.getTitle(),n.getMessage(),n.getWorkspace()==null?null:n.getWorkspace().getId(),n.getReadAt(),n.getCreatedAt())).toList();
  return ApiResponse.ok(new ListResponse(items,repo.countByRecipientIdAndReadAtIsNull(u.getId())));
 }
 @Transactional @PatchMapping("/{id}/read") public ApiResponse<Void> read(@AuthenticationPrincipal User u,@PathVariable Long id){Notification n=repo.findById(id).orElseThrow(()->new ApiException(404,"Notification not found"));if(!n.getRecipient().getId().equals(u.getId()))throw new ApiException(403,"Notification access denied");n.setReadAt(Instant.now());repo.save(n);return ApiResponse.ok("Notification marked as read",null);}
 @Transactional @PatchMapping("/read-all") public ApiResponse<Void> readAll(@AuthenticationPrincipal User u){for(Notification n:repo.findByRecipientIdOrderByCreatedAtDesc(u.getId()))if(n.getReadAt()==null){n.setReadAt(Instant.now());repo.save(n);}return ApiResponse.ok("Notifications marked as read",null);}
}
