package com.syncspace.entity;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="chat_messages")
public class ChatMessage {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="workspace_id",nullable=false) private Workspace workspace;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="sender_id",nullable=false) private User sender;
 @Column(nullable=false,columnDefinition="TEXT") private String message;
 @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt=Instant.now();
 @Column(name="edited_at") private Instant editedAt;
 @Column(name="deleted_at") private Instant deletedAt;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="reply_to_id") private ChatMessage replyTo;
 public Long getId(){return id;} public Workspace getWorkspace(){return workspace;} public void setWorkspace(Workspace v){workspace=v;}
 public User getSender(){return sender;} public void setSender(User v){sender=v;}
 public String getMessage(){return message;} public void setMessage(String v){message=v;} public Instant getCreatedAt(){return createdAt;}
 public Instant getEditedAt(){return editedAt;} public void setEditedAt(Instant v){editedAt=v;}
 public Instant getDeletedAt(){return deletedAt;} public void setDeletedAt(Instant v){deletedAt=v;}
 public ChatMessage getReplyTo(){return replyTo;} public void setReplyTo(ChatMessage v){replyTo=v;}
}
