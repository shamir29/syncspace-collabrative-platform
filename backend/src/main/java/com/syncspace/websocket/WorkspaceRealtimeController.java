package com.syncspace.websocket;

import com.syncspace.entity.User;
import com.syncspace.exception.ApiException;
import com.syncspace.repository.WorkspaceMemberRepository;
import com.syncspace.repository.UserRepository;
import jakarta.annotation.PreDestroy;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Controller;
import java.security.Principal;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.ConcurrentHashMap;

@Controller
public class WorkspaceRealtimeController {
 private final WorkspaceMemberRepository members;
 private final UserRepository users;
 private final SimpMessagingTemplate broker;
 private final ScheduledExecutorService scheduler=Executors.newSingleThreadScheduledExecutor(r->{Thread t=new Thread(r,"workspace-typing-expiry");t.setDaemon(true);return t;});
 private final ConcurrentMap<String,ScheduledFuture<?>> typingTimers=new ConcurrentHashMap<>();

 public WorkspaceRealtimeController(WorkspaceMemberRepository members,UserRepository users,SimpMessagingTemplate broker){
  this.members=members;this.users=users;this.broker=broker;
 }

 @MessageMapping("/workspaces/{workspaceId}/typing")
 public void typing(@DestinationVariable Long workspaceId,@Payload Map<String,Object> payload,Principal principal){
  if(!(principal instanceof UsernamePasswordAuthenticationToken auth))throw new ApiException(401,"Authentication required");
  User user=users.findByEmail(auth.getName()).orElseThrow(()->new ApiException(401,"Unknown user"));
  if(members.findByWorkspaceIdAndUserId(workspaceId,user.getId()).isEmpty())throw new ApiException(403,"Workspace access denied");
  boolean typing=Boolean.TRUE.equals(payload.get("typing"));
  String key=workspaceId+":"+user.getId();
  ScheduledFuture<?> previous=typingTimers.remove(key);if(previous!=null)previous.cancel(false);
  if(typing)typingTimers.put(key,scheduler.schedule(()->publishTyping(workspaceId,user,false),5,TimeUnit.SECONDS));
  publishTyping(workspaceId,user,typing);
 }
 private void publishTyping(Long workspaceId,User user,boolean typing){
  Map<String,Object> event=new LinkedHashMap<>();
  event.put("eventId",UUID.randomUUID().toString());
  event.put("workspaceId",workspaceId);
  event.put("actorId",user.getId());
  event.put("eventType",typing?"USER_TYPING":"USER_STOPPED_TYPING");
  event.put("timestamp",Instant.now());
  event.put("payload",Map.of("fullName",user.getFullName()));
  broker.convertAndSend("/topic/workspaces/"+workspaceId,(Object)event);
 }
 @PreDestroy public void stopScheduler(){scheduler.shutdownNow();}
}
