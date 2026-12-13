package com.syncspace.controller;
import com.syncspace.dto.ApiResponse;
import com.syncspace.dto.workspace.PresenceResponse;
import com.syncspace.entity.User;
import com.syncspace.service.PresenceService;
import com.syncspace.service.WorkspaceService;
import com.syncspace.repository.WorkspaceMemberRepository;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;
@RestController @RequestMapping("/api/v1/workspaces/{workspaceId}/presence")
public class PresenceController {
 private final WorkspaceService workspaces; private final WorkspaceMemberRepository members; private final PresenceService presence;
 public PresenceController(WorkspaceService workspaces,WorkspaceMemberRepository members,PresenceService presence){this.workspaces=workspaces;this.members=members;this.presence=presence;}
 @GetMapping @Transactional(readOnly=true) public ApiResponse<List<PresenceResponse>> list(@AuthenticationPrincipal User user,@PathVariable Long workspaceId){
  var workspace=workspaces.requireWorkspace(workspaceId);workspaces.requireMember(workspace,user);
  List<PresenceResponse> rows=members.findByWorkspaceId(workspaceId).stream().map(m->{User u=m.getUser();return new PresenceResponse(u.getId(),u.getFullName(),u.getEmail(),m.getRole().name(),presence.isOnline(u.getId()),presence.lastSeen(u.getId()));}).toList();
  return ApiResponse.ok(rows);
 }
}
