package com.syncspace.service;
import com.syncspace.dto.workspace.WorkspaceDtos.*;
import com.syncspace.entity.*;
import com.syncspace.enums.WorkspaceRole;
import com.syncspace.exception.ApiException;
import com.syncspace.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.*;

@Service
@Transactional(readOnly = true)
public class WorkspaceService {
 private final WorkspaceRepository workspaces; private final WorkspaceMemberRepository members;
 private final WorkspaceInvitationRepository invitations; private final ActivityLogRepository activity;
 private final NotificationRepository notifications; private final UserRepository users;
 private final org.springframework.messaging.simp.SimpMessagingTemplate broker;
 public WorkspaceService(WorkspaceRepository workspaces,WorkspaceMemberRepository members,WorkspaceInvitationRepository invitations,ActivityLogRepository activity,NotificationRepository notifications,UserRepository users,org.springframework.messaging.simp.SimpMessagingTemplate broker){this.workspaces=workspaces;this.members=members;this.invitations=invitations;this.activity=activity;this.notifications=notifications;this.users=users;this.broker=broker;}
 @Transactional public WorkspaceResponse create(User owner,CreateRequest r){
  Workspace w=new Workspace();w.setName(r.name().trim());w.setDescription(r.description());w.setOwner(owner);w=workspaces.save(w);
  WorkspaceMember m=new WorkspaceMember();m.setWorkspace(w);m.setUser(owner);m.setRole(WorkspaceRole.OWNER);members.save(m);
  log(w,owner,"WORKSPACE_CREATED","WORKSPACE",w.getId(),"{\"name\":\""+escape(w.getName())+"\"}");
  return response(w);
 }
 public List<WorkspaceResponse> list(User u){return members.findByUserId(u.getId()).stream().map(m->response(m.getWorkspace())).toList();}
 public WorkspaceResponse get(User u,Long id){Workspace w=workspaces.findById(id).orElseThrow(()->new ApiException(404,"Workspace not found"));requireMember(w,u);return response(w);}
 @Transactional public WorkspaceResponse update(User u,Long id,UpdateRequest r){Workspace w=workspaces.findById(id).orElseThrow(()->new ApiException(404,"Workspace not found"));requireRole(w,u,WorkspaceRole.ADMIN);w.setName(r.name().trim());w.setDescription(r.description());log(w,u,"WORKSPACE_UPDATED","WORKSPACE",id,"{}");return response(workspaces.save(w));}
 @Transactional public void delete(User u,Long id){Workspace w=workspaces.findById(id).orElseThrow(()->new ApiException(404,"Workspace not found"));if(!w.getOwner().getId().equals(u.getId()))throw new ApiException(403,"Only the workspace owner can delete it");workspaces.delete(w);}
 public List<MemberResponse> memberList(User u,Long id){Workspace w=requireWorkspace(id);requireMember(w,u);return members.findByWorkspaceId(id).stream().map(m->new MemberResponse(m.getUser().getId(),m.getUser().getFullName(),m.getUser().getEmail(),m.getUser().getAvatarUrl(),m.getRole(),m.getJoinedAt())).toList();}
 @Transactional public MemberResponse removeMember(User u,Long id,Long userId){Workspace w=requireWorkspace(id);requireRole(w,u,WorkspaceRole.ADMIN);WorkspaceMember target=members.findByWorkspaceIdAndUserId(id,userId).orElseThrow(()->new ApiException(404,"Member not found"));if(target.getRole()==WorkspaceRole.OWNER)throw new ApiException(403,"Owner cannot be removed");members.delete(target);log(w,u,"MEMBER_REMOVED","MEMBER",userId,"{}");return new MemberResponse(target.getUser().getId(),target.getUser().getFullName(),target.getUser().getEmail(),target.getUser().getAvatarUrl(),target.getRole(),target.getJoinedAt());}
 @Transactional public MemberResponse role(User u,Long id,Long userId,WorkspaceRole role){Workspace w=requireWorkspace(id);requireRole(w,u,WorkspaceRole.ADMIN);if(role==WorkspaceRole.OWNER)throw new ApiException(400,"Ownership transfer is not supported");WorkspaceMember target=members.findByWorkspaceIdAndUserId(id,userId).orElseThrow(()->new ApiException(404,"Member not found"));if(target.getRole()==WorkspaceRole.OWNER)throw new ApiException(403,"The workspace owner's role cannot be changed");target.setRole(role);members.save(target);log(w,u,"MEMBER_ROLE_UPDATED","MEMBER",userId,"{}");return new MemberResponse(target.getUser().getId(),target.getUser().getFullName(),target.getUser().getEmail(),target.getUser().getAvatarUrl(),target.getRole(),target.getJoinedAt());}
 @Transactional public String invite(User u,Long id,InviteRequest r){
  Workspace w=requireWorkspace(id);requireRole(w,u,WorkspaceRole.ADMIN);
  if(r.role()==WorkspaceRole.OWNER)throw new ApiException(403,"Only the workspace owner can invite an owner");
  String email=r.email().trim().toLowerCase();
  if(members.findByWorkspaceId(id).stream().anyMatch(m->m.getUser().getEmail().equalsIgnoreCase(email)))throw new ApiException(409,"This user is already a workspace member");
  String token=UUID.randomUUID()+"-"+UUID.randomUUID();String hash=hash(token);
  WorkspaceInvitation inv=new WorkspaceInvitation();inv.setWorkspace(w);inv.setInvitedEmail(email);inv.setInvitationTokenHash(hash);inv.setRole(r.role()==null?WorkspaceRole.MEMBER:r.role());inv.setInvitedBy(u);inv.setExpiresAt(Instant.now().plusSeconds(604800));invitations.save(inv);
  users.findByEmail(email).ifPresent(recipient->{
   Notification n=new Notification();n.setRecipient(recipient);n.setWorkspace(w);n.setType("WORKSPACE_INVITATION");n.setTitle("Workspace invitation");n.setMessage("You were invited to join "+w.getName());notifications.save(n);
   broker.convertAndSendToUser(recipient.getEmail(),"queue/notifications",Map.of("eventType","NOTIFICATION_CREATED","payload",n.getId()));
  });
  log(w,u,"MEMBER_INVITED","INVITATION",inv.getId(),"{}");broadcast(w,u,"WORKSPACE_UPDATED",Map.of("invitationId",inv.getId()));return token;
 }
 @Transactional public WorkspaceResponse accept(User u,AcceptInvitationRequest r){
  String hash=hash(r.token());WorkspaceInvitation inv=invitations.findByInvitationTokenHash(hash).orElseThrow(()->new ApiException(404,"Invitation not found"));
  if(inv.getAcceptedAt()!=null)throw new ApiException(409,"Invitation already accepted");if(inv.getRejectedAt()!=null)throw new ApiException(409,"Invitation was rejected");if(inv.getExpiresAt().isBefore(Instant.now()))throw new ApiException(410,"Invitation expired");
  if(!inv.getInvitedEmail().equalsIgnoreCase(u.getEmail()))throw new ApiException(403,"This invitation belongs to another email");
  WorkspaceMember existing=members.findByWorkspaceIdAndUserId(inv.getWorkspace().getId(),u.getId()).orElse(null);if(existing==null){WorkspaceMember m=new WorkspaceMember();m.setWorkspace(inv.getWorkspace());m.setUser(u);m.setRole(inv.getRole());members.save(m);}inv.setAcceptedAt(Instant.now());invitations.save(inv);log(inv.getWorkspace(),u,"MEMBER_JOINED","MEMBER",u.getId(),"{}");broadcast(inv.getWorkspace(),u,"USER_JOINED",Map.of("userId",u.getId(),"fullName",u.getFullName()));return response(inv.getWorkspace());
 }
 @Transactional public void reject(User u,AcceptInvitationRequest r){
  WorkspaceInvitation inv=invitations.findByInvitationTokenHash(hash(r.token())).orElseThrow(()->new ApiException(404,"Invitation not found"));
  if(!inv.getInvitedEmail().equalsIgnoreCase(u.getEmail()))throw new ApiException(403,"This invitation belongs to another email");
  if(inv.getAcceptedAt()!=null)throw new ApiException(409,"Invitation already accepted");
  if(inv.getRejectedAt()!=null)throw new ApiException(409,"Invitation already rejected");
  inv.setRejectedAt(Instant.now());invitations.save(inv);
 }
 public Workspace requireWorkspace(Long id){return workspaces.findById(id).orElseThrow(()->new ApiException(404,"Workspace not found"));}
 public void requireMember(Workspace w,User u){members.findByWorkspaceIdAndUserId(w.getId(),u.getId()).orElseThrow(()->new ApiException(403,"Workspace access denied"));}
 public void requireRole(Workspace w,User u,WorkspaceRole minimum){
  WorkspaceMember m=members.findByWorkspaceIdAndUserId(w.getId(),u.getId()).orElseThrow(()->new ApiException(403,"Workspace access denied"));
  int rank=m.getRole()==WorkspaceRole.OWNER?3:m.getRole()==WorkspaceRole.ADMIN?2:1;int need=minimum==WorkspaceRole.OWNER?3:minimum==WorkspaceRole.ADMIN?2:1;if(rank<need)throw new ApiException(403,"Insufficient workspace permissions");
 }
 private WorkspaceResponse response(Workspace w){return new WorkspaceResponse(w.getId(),w.getName(),w.getDescription(),w.getOwner().getId(),w.getCreatedAt());}
 private void log(Workspace w,User u,String action,String type,Long id,String json){ActivityLog a=new ActivityLog();a.setWorkspace(w);a.setActor(u);a.setActionType(action);a.setEntityType(type);a.setEntityId(id);a.setMetadataJson(json);activity.save(a);}
 private void broadcast(Workspace w,User actor,String eventType,Object payload){Map<String,Object> event=new LinkedHashMap<>();event.put("eventId",UUID.randomUUID().toString());event.put("eventType",eventType);event.put("workspaceId",w.getId());event.put("actorId",actor.getId());event.put("timestamp",Instant.now());event.put("payload",payload);broker.convertAndSend("/topic/workspaces/"+w.getId(),(Object)event);}
 private String escape(String s){return s.replace("\\","\\\\").replace("\"","\\\"");}
 private String hash(String value){try{MessageDigest d=MessageDigest.getInstance("SHA-256");StringBuilder b=new StringBuilder();for(byte x:d.digest(value.getBytes(java.nio.charset.StandardCharsets.UTF_8)))b.append(String.format("%02x",x));return b.toString();}catch(Exception e){throw new RuntimeException(e);}}
}
