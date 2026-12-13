package com.syncspace.entity;
import com.syncspace.enums.CardPriority; import com.syncspace.enums.CardStatus;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="board_cards")
public class BoardCard {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="workspace_id",nullable=false) private Workspace workspace;
 @Column(nullable=false) private String title;
 @Column(columnDefinition="TEXT") private String description;
 @Enumerated(EnumType.STRING) @Column(nullable=false) private CardStatus status=CardStatus.TO_DO;
 @Enumerated(EnumType.STRING) @Column(nullable=false) private CardPriority priority=CardPriority.MEDIUM;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="assignee_id") private User assignee;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="created_by",nullable=false) private User createdBy;
 @Column(nullable=false) private Integer position=0;
 @Version @Column(nullable=false) private Integer version=0;
 @Column(name="due_date") private Instant dueDate;
 @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt=Instant.now();
 @Column(name="updated_at",nullable=false) private Instant updatedAt=Instant.now();
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Workspace getWorkspace(){return workspace;} public void setWorkspace(Workspace v){workspace=v;}
 public String getTitle(){return title;} public void setTitle(String v){title=v;}
 public String getDescription(){return description;} public void setDescription(String v){description=v;}
 public CardStatus getStatus(){return status;} public void setStatus(CardStatus v){status=v;}
 public CardPriority getPriority(){return priority;} public void setPriority(CardPriority v){priority=v;}
 public User getAssignee(){return assignee;} public void setAssignee(User v){assignee=v;}
 public User getCreatedBy(){return createdBy;} public void setCreatedBy(User v){createdBy=v;}
 public Integer getPosition(){return position;} public void setPosition(Integer v){position=v;}
 public Integer getVersion(){return version;} public void setVersion(Integer v){version=v;}
 public Instant getDueDate(){return dueDate;} public void setDueDate(Instant v){dueDate=v;}
 public Instant getCreatedAt(){return createdAt;} public Instant getUpdatedAt(){return updatedAt;}
}
