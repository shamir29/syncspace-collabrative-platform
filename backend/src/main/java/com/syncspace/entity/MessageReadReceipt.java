package com.syncspace.entity;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="message_read_receipts",uniqueConstraints=@UniqueConstraint(columnNames={"message_id","user_id"}))
public class MessageReadReceipt {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="message_id",nullable=false) private ChatMessage message;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="user_id",nullable=false) private User user;
 @Column(name="read_at",nullable=false,updatable=false) private Instant readAt=Instant.now();
 public Long getId(){return id;} public ChatMessage getMessage(){return message;} public void setMessage(ChatMessage v){message=v;}
 public User getUser(){return user;} public void setUser(User v){user=v;} public Instant getReadAt(){return readAt;}
}
