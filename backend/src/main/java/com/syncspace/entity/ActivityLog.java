package com.syncspace.entity;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="activity_logs")
public class ActivityLog {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="workspace_id",nullable=false) private Workspace workspace;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="actor_id",nullable=false) private User actor;
 @Column(name="action_type",nullable=false) private String actionType;
 @Column(name="entity_type") private String entityType;
 @Column(name="entity_id") private Long entityId;
 @Column(name="metadata_json",columnDefinition="TEXT") private String metadataJson;
 @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt=Instant.now();
 public Long getId(){return id;} public Workspace getWorkspace(){return workspace;} public void setWorkspace(Workspace v){workspace=v;}
 public User getActor(){return actor;} public void setActor(User v){actor=v;} public String getActionType(){return actionType;} public void setActionType(String v){actionType=v;}
 public String getEntityType(){return entityType;} public void setEntityType(String v){entityType=v;} public Long getEntityId(){return entityId;} public void setEntityId(Long v){entityId=v;}
 public String getMetadataJson(){return metadataJson;} public void setMetadataJson(String v){metadataJson=v;} public Instant getCreatedAt(){return createdAt;}
}
