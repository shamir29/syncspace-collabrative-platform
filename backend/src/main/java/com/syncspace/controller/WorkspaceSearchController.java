package com.syncspace.controller;
import com.syncspace.dto.ApiResponse;
import com.syncspace.entity.User;
import com.syncspace.exception.ApiException;
import com.syncspace.repository.*;
import com.syncspace.service.WorkspaceService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import org.springframework.transaction.annotation.Transactional;

@RestController
@RequestMapping("/api/v1/workspaces/{workspaceId}/search")
public class WorkspaceSearchController {
 private final WorkspaceService workspaces;
 private final BoardCardRepository cards;
 private final WorkspaceMemberRepository members;
 private final ChatMessageRepository messages;
 private final ActivityLogRepository activity;

 public WorkspaceSearchController(WorkspaceService workspaces,BoardCardRepository cards,WorkspaceMemberRepository members,ChatMessageRepository messages,ActivityLogRepository activity){
  this.workspaces=workspaces;this.cards=cards;this.members=members;this.messages=messages;this.activity=activity;
 }

 @GetMapping @Transactional(readOnly=true)
 public ApiResponse<Map<String,Object>> search(@AuthenticationPrincipal User u,@PathVariable Long workspaceId,@RequestParam String q){
  var workspace=workspaces.requireWorkspace(workspaceId);workspaces.requireMember(workspace,u);
  String query=q.trim().toLowerCase();
  if(query.isBlank())throw new ApiException(400,"Search query is required");
  var taskResults=cards.search(workspaceId,query,null,null,null).stream().limit(50).map(c->Map.<String,Object>of("id",c.getId(),"title",c.getTitle(),"status",c.getStatus(),"priority",c.getPriority())).toList();
  var memberResults=members.findByWorkspaceId(workspaceId).stream().filter(m->m.getUser().getFullName().toLowerCase().contains(query)||m.getUser().getEmail().toLowerCase().contains(query)).limit(50).map(m->Map.<String,Object>of("id",m.getUser().getId(),"name",m.getUser().getFullName(),"email",m.getUser().getEmail(),"role",m.getRole())).toList();
  var messageResults=messages.findTop100ByWorkspaceIdOrderByCreatedAtDesc(workspaceId).stream().filter(m->m.getDeletedAt()==null&&m.getMessage().toLowerCase().contains(query)).limit(50).map(m->Map.<String,Object>of("id",m.getId(),"message",m.getMessage(),"sender",m.getSender().getFullName(),"createdAt",m.getCreatedAt())).toList();
  var activityResults=activity.findTop100ByWorkspaceIdOrderByCreatedAtDesc(workspaceId).stream().filter(a->a.getActionType().toLowerCase().contains(query)||(a.getMetadataJson()!=null&&a.getMetadataJson().toLowerCase().contains(query))).limit(50).map(a->Map.<String,Object>of("id",a.getId(),"actionType",a.getActionType(),"actor",a.getActor().getFullName(),"createdAt",a.getCreatedAt())).toList();
  Map<String,Object> result=new LinkedHashMap<>();result.put("tasks",taskResults);result.put("members",memberResults);result.put("messages",messageResults);result.put("activity",activityResults);
  return ApiResponse.ok(result);
 }
}
