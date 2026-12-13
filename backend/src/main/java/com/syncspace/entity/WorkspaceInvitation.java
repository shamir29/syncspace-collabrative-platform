package com.syncspace.entity;
import com.syncspace.enums.WorkspaceRole;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="workspace_invitations")
public class WorkspaceInvitation {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="workspace_id",nullable=false) private Workspace workspace;
 @Column(name="invited_email",nullable=false) private String invitedEmail;
 @Column(name="invitation_token_hash",nullable=false) private String invitationTokenHash;
 @Enumerated(EnumType.STRING) @Column(nullable=false) private WorkspaceRole role;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="invited_by",nullable=false) private User invitedBy;
 @Column(name="expires_at",nullable=false) private Instant expiresAt;
 @Column(name="accepted_at") private Instant acceptedAt;
 @Column(name="rejected_at") private Instant rejectedAt;
 @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt=Instant.now();
 public Long getId(){return id;} public Workspace getWorkspace(){return workspace;} public void setWorkspace(Workspace v){workspace=v;}
 public String getInvitedEmail(){return invitedEmail;} public void setInvitedEmail(String v){invitedEmail=v;}
 public String getInvitationTokenHash(){return invitationTokenHash;} public void setInvitationTokenHash(String v){invitationTokenHash=v;}
 public WorkspaceRole getRole(){return role;} public void setRole(WorkspaceRole v){role=v;} public User getInvitedBy(){return invitedBy;} public void setInvitedBy(User v){invitedBy=v;}
 public Instant getExpiresAt(){return expiresAt;} public void setExpiresAt(Instant v){expiresAt=v;} public Instant getAcceptedAt(){return acceptedAt;} public void setAcceptedAt(Instant v){acceptedAt=v;} public Instant getRejectedAt(){return rejectedAt;} public void setRejectedAt(Instant v){rejectedAt=v;} public Instant getCreatedAt(){return createdAt;}
}
