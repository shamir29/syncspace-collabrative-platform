package com.syncspace.controller;
import com.syncspace.dto.ApiResponse;
import com.syncspace.dto.workspace.WorkspaceDtos.*;
import com.syncspace.entity.User;
import com.syncspace.enums.WorkspaceRole;
import com.syncspace.service.WorkspaceService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/v1")
public class WorkspaceController {
 private final WorkspaceService service;
 public WorkspaceController(WorkspaceService service){this.service=service;}
 @PostMapping("/workspaces") public ApiResponse<WorkspaceResponse> create(@AuthenticationPrincipal User u,@Valid @RequestBody CreateRequest r){return ApiResponse.ok("Workspace created",service.create(u,r));}
 @GetMapping("/workspaces") public ApiResponse<List<WorkspaceResponse>> list(@AuthenticationPrincipal User u){return ApiResponse.ok(service.list(u));}
 @GetMapping("/workspaces/{id}") public ApiResponse<WorkspaceResponse> get(@AuthenticationPrincipal User u,@PathVariable Long id){return ApiResponse.ok(service.get(u,id));}
 @PutMapping("/workspaces/{id}") public ApiResponse<WorkspaceResponse> update(@AuthenticationPrincipal User u,@PathVariable Long id,@Valid @RequestBody UpdateRequest r){return ApiResponse.ok(service.update(u,id,r));}
 @DeleteMapping("/workspaces/{id}") public ApiResponse<Void> delete(@AuthenticationPrincipal User u,@PathVariable Long id){service.delete(u,id);return ApiResponse.ok("Workspace deleted",null);}
 @GetMapping("/workspaces/{id}/members") public ApiResponse<List<MemberResponse>> members(@AuthenticationPrincipal User u,@PathVariable Long id){return ApiResponse.ok(service.memberList(u,id));}
 @DeleteMapping("/workspaces/{id}/members/{userId}") public ApiResponse<MemberResponse> remove(@AuthenticationPrincipal User u,@PathVariable Long id,@PathVariable Long userId){return ApiResponse.ok("Member removed",service.removeMember(u,id,userId));}
 @PatchMapping("/workspaces/{id}/members/{userId}/role") public ApiResponse<MemberResponse> role(@AuthenticationPrincipal User u,@PathVariable Long id,@PathVariable Long userId,@RequestBody Map<String,String> body){return ApiResponse.ok("Role updated",service.role(u,id,userId,WorkspaceRole.valueOf(body.get("role").toUpperCase())));}
 @PostMapping("/workspaces/{id}/invitations") public ApiResponse<Map<String,String>> invite(@AuthenticationPrincipal User u,@PathVariable Long id,@Valid @RequestBody InviteRequest r){return ApiResponse.ok("Invitation created",Map.of("token",service.invite(u,id,r)));}
 @PostMapping("/invitations/accept") public ApiResponse<WorkspaceResponse> accept(@AuthenticationPrincipal User u,@Valid @RequestBody AcceptInvitationRequest r){return ApiResponse.ok("Invitation accepted",service.accept(u,r));}
 @PostMapping("/invitations/reject") public ApiResponse<Void> reject(@AuthenticationPrincipal User u,@Valid @RequestBody AcceptInvitationRequest r){service.reject(u,r);return ApiResponse.ok("Invitation rejected",null);}
}
