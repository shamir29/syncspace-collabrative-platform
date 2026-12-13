package com.syncspace.entity;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="card_attachments")
public class CardAttachment {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="card_id",nullable=false) private BoardCard card;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="uploaded_by",nullable=false) private User uploadedBy;
 @Column(name="file_name",nullable=false) private String fileName;
 @Column(name="storage_key",nullable=false,length=500) private String storageKey;
 @Column(name="public_url",length=1000) private String publicUrl;
 @Column(name="content_type",length=120) private String contentType;
 @Column(name="file_size") private Long fileSize;
 @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt=Instant.now();

 public Long getId(){return id;}
 public BoardCard getCard(){return card;} public void setCard(BoardCard v){card=v;}
 public User getUploadedBy(){return uploadedBy;} public void setUploadedBy(User v){uploadedBy=v;}
 public String getFileName(){return fileName;} public void setFileName(String v){fileName=v;}
 public String getStorageKey(){return storageKey;} public void setStorageKey(String v){storageKey=v;}
 public String getPublicUrl(){return publicUrl;} public void setPublicUrl(String v){publicUrl=v;}
 public String getContentType(){return contentType;} public void setContentType(String v){contentType=v;}
 public Long getFileSize(){return fileSize;} public void setFileSize(Long v){fileSize=v;}
 public Instant getCreatedAt(){return createdAt;}
}
