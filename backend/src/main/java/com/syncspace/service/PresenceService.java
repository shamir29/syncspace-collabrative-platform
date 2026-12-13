package com.syncspace.service;

import com.syncspace.entity.User;
import com.syncspace.repository.UserRepository;
import com.syncspace.repository.WorkspaceMemberRepository;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;
import java.security.Principal;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class PresenceService {
 private final Map<Long,Set<String>> sessions=new ConcurrentHashMap<>();
 private final Map<Long,Instant> lastSeen=new ConcurrentHashMap<>();
 private final Map<String,Long> sessionUsers=new ConcurrentHashMap<>();
 private final UserRepository users;
 private final WorkspaceMemberRepository members;
 private final SimpMessagingTemplate broker;

 public PresenceService(UserRepository users,WorkspaceMemberRepository members,SimpMessagingTemplate broker){
  this.users=users;this.members=members;this.broker=broker;
 }

 @EventListener public void onConnected(SessionConnectedEvent event){
  StompHeaderAccessor accessor=StompHeaderAccessor.wrap(event.getMessage());
  Principal principal=accessor.getUser();
  if(principal==null)return;
  User user=users.findByEmail(principal.getName()).orElse(null);
  if(user==null)return;
  String sessionId=accessor.getSessionId();
  if(sessionId==null)return;
  Set<String> active=sessions.computeIfAbsent(user.getId(),key->ConcurrentHashMap.newKeySet());
  boolean first=active.isEmpty();
  active.add(sessionId);
  sessionUsers.put(sessionId,user.getId());
  lastSeen.remove(user.getId());
  if(first)publish(user,true);
 }

 @EventListener public void onDisconnected(SessionDisconnectEvent event){
  String sessionId=event.getSessionId();
  Long userId=sessionUsers.remove(sessionId);
  if(userId==null)return;
  Set<String> active=sessions.get(userId);
  if(active==null)return;
  active.remove(sessionId);
  if(active.isEmpty()){
   sessions.remove(userId,active);
   Instant seen=Instant.now();lastSeen.put(userId,seen);
   users.findById(userId).ifPresent(user->publish(user,false));
  }
 }

 public boolean isOnline(Long userId){Set<String> active=sessions.get(userId);return active!=null&&!active.isEmpty();}
 public Instant lastSeen(Long userId){return lastSeen.get(userId);}
 private void publish(User user,boolean online){
  Map<String,Object> event=new LinkedHashMap<>();
  event.put("eventId",UUID.randomUUID().toString());event.put("actorId",user.getId());
  event.put("eventType",online?"USER_JOINED":"USER_LEFT");event.put("timestamp",Instant.now());
  event.put("payload",Map.of("userId",user.getId(),"fullName",user.getFullName(),"online",online));
  members.findByUserId(user.getId()).forEach(member->broker.convertAndSend("/topic/workspaces/"+member.getWorkspace().getId(),(Object)event));
 }
}
