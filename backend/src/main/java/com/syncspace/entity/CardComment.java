package com.syncspace.entity;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="card_comments")
public class CardComment {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="card_id",nullable=false) private BoardCard card;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="user_id",nullable=false) private User user;
 @Column(nullable=false,columnDefinition="TEXT") private String comment;
 @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt=Instant.now();
 @Column(name="edited_at") private Instant editedAt;
 @Column(name="deleted_at") private Instant deletedAt;
 public Long getId(){return id;} public BoardCard getCard(){return card;} public void setCard(BoardCard v){card=v;}
 public User getUser(){return user;} public void setUser(User v){user=v;} public String getComment(){return comment;} public void setComment(String v){comment=v;} public Instant getCreatedAt(){return createdAt;}
 public Instant getEditedAt(){return editedAt;} public void setEditedAt(Instant v){editedAt=v;}
 public Instant getDeletedAt(){return deletedAt;} public void setDeletedAt(Instant v){deletedAt=v;}
}
