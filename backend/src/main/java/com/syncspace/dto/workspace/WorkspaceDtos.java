package com.syncspace.dto.workspace;
import com.syncspace.enums.WorkspaceRole;
import jakarta.validation.constraints.NotBlank;
import java.time.Instant;
public class WorkspaceDtos {
 public record CreateRequest(@NotBlank String name,String description){}
 public record UpdateRequest(@NotBlank String name,String description){}
 public record WorkspaceResponse(Long id,String name,String description,Long ownerId,Instant createdAt){}
 public record MemberResponse(Long id,String fullName,String email,String avatarUrl,WorkspaceRole role,Instant joinedAt){}
 public record InviteRequest(@NotBlank String email,WorkspaceRole role){}
 public record AcceptInvitationRequest(@NotBlank String token){}
}
