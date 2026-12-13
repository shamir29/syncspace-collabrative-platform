package com.syncspace.entity;
import com.syncspace.enums.WorkspaceRole;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="workspace_members")
public class WorkspaceMember {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="workspace_id",nullable=false) private Workspace workspace;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="user_id",nullable=false) private User user;
 @Enumerated(EnumType.STRING) @Column(nullable=false) private WorkspaceRole role;
 @Column(name="joined_at",nullable=false,updatable=false) private Instant joinedAt=Instant.now();
 public Long getId(){return id;} public Workspace getWorkspace(){return workspace;} public void setWorkspace(Workspace v){workspace=v;}
 public User getUser(){return user;} public void setUser(User v){user=v;}
 public WorkspaceRole getRole(){return role;} public void setRole(WorkspaceRole v){role=v;} public Instant getJoinedAt(){return joinedAt;}
}
