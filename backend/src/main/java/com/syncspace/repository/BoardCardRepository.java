package com.syncspace.repository;
import com.syncspace.entity.BoardCard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
public interface BoardCardRepository extends JpaRepository<BoardCard,Long> {
 List<BoardCard> findByWorkspaceIdOrderByPositionAsc(Long workspaceId);

 @Query("""
  select c from BoardCard c
  where c.workspace.id = :workspaceId
    and (:search is null or lower(c.title) like lower(concat('%', :search, '%')) or lower(coalesce(c.description, '')) like lower(concat('%', :search, '%')))
    and (:status is null or c.status = :status)
    and (:priority is null or c.priority = :priority)
    and (:assigneeId is null or c.assignee.id = :assigneeId)
  order by c.position asc
  """)
 List<BoardCard> search(
  @Param("workspaceId") Long workspaceId,
  @Param("search") String search,
  @Param("status") com.syncspace.enums.CardStatus status,
  @Param("priority") com.syncspace.enums.CardPriority priority,
  @Param("assigneeId") Long assigneeId);

 @Query("""
  select count(c) as assignedTasks,
   count(case when c.status = com.syncspace.enums.CardStatus.DONE then c.id else null end) as completedTasks,
   count(case when c.status = com.syncspace.enums.CardStatus.IN_PROGRESS then c.id else null end) as inProgressTasks,
   count(case when c.dueDate is not null and c.dueDate < :now and c.status <> com.syncspace.enums.CardStatus.DONE then c.id else null end) as overdueTasks
  from BoardCard c
  where c.assignee.id = :userId
   and c.workspace.id in (select m.workspace.id from WorkspaceMember m where m.user.id = :userId)
  """)
 DashboardTaskCounts dashboardTaskCounts(@Param("userId") Long userId, @Param("now") java.time.Instant now);

 interface DashboardTaskCounts {
  long getAssignedTasks();
  long getCompletedTasks();
  long getInProgressTasks();
  long getOverdueTasks();
 }
}
