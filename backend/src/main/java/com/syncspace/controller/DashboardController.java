package com.syncspace.controller;
import com.syncspace.dto.ApiResponse;
import com.syncspace.entity.User;
import com.syncspace.repository.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.time.Instant;
import com.syncspace.service.PresenceService;
import org.springframework.transaction.annotation.Transactional;
@RestController @RequestMapping("/api/v1/dashboard")
public class DashboardController {
 private final WorkspaceMemberRepository members; private final BoardCardRepository cards; private final NotificationRepository notifications; private final ActivityLogRepository activity; private final PresenceService presence;
 public DashboardController(WorkspaceMemberRepository members,BoardCardRepository cards,NotificationRepository notifications,ActivityLogRepository activity,PresenceService presence){this.members=members;this.cards=cards;this.notifications=notifications;this.activity=activity;this.presence=presence;}
 @Transactional(readOnly=true) @GetMapping("/summary") public ApiResponse<Map<String,Object>> summary(@AuthenticationPrincipal User u){
  long workspaceCount=members.countByUserId(u.getId());
  BoardCardRepository.DashboardTaskCounts taskCounts=cards.dashboardTaskCounts(u.getId(),Instant.now());
  long assigned=taskCounts.getAssignedTasks();
  long completed=taskCounts.getCompletedTasks();
  Map<String,Object> data=new LinkedHashMap<>();
  data.put("totalWorkspaces",workspaceCount);data.put("assignedTasks",assigned);data.put("completedTasks",completed);data.put("pendingTasks",assigned-completed);
  data.put("inProgressTasks",taskCounts.getInProgressTasks());data.put("overdueTasks",taskCounts.getOverdueTasks());data.put("activeMembers",members.countMembersInWorkspacesOfUser(u.getId()));
  data.put("unreadNotifications",notifications.countByRecipientIdAndReadAtIsNull(u.getId()));
  var workspaceIds=members.findByUserId(u.getId()).stream().map(m->m.getWorkspace().getId()).toList();
  var upcoming=workspaceIds.stream().flatMap(id->cards.findByWorkspaceIdOrderByPositionAsc(id).stream())
   .filter(c->c.getDueDate()!=null&&!c.getStatus().name().equals("DONE")&&c.getDueDate().isAfter(Instant.now()))
   .sorted(java.util.Comparator.comparing(com.syncspace.entity.BoardCard::getDueDate))
   .limit(10)
   .map(c->Map.of("id",c.getId(),"title",c.getTitle(),"dueDate",c.getDueDate(),"workspaceId",c.getWorkspace().getId()))
   .toList();
  var recentActivity=workspaceIds.stream().flatMap(id->activity.findTop100ByWorkspaceIdOrderByCreatedAtDesc(id).stream())
   .sorted(java.util.Comparator.comparing(com.syncspace.entity.ActivityLog::getCreatedAt).reversed())
   .limit(10)
   .map(a->Map.of("id",a.getId(),"actionType",a.getActionType(),"actorName",a.getActor().getFullName(),"createdAt",a.getCreatedAt()))
   .toList();
  data.put("upcomingDeadlines",upcoming);data.put("recentActivity",recentActivity);
  data.put("recentWorkspaces",members.findByUserId(u.getId()).stream().limit(6).map(m->m.getWorkspace().getId()).toList());
  long onlineMembers=members.findByUserId(u.getId()).stream()
   .flatMap(m->members.findByWorkspaceId(m.getWorkspace().getId()).stream())
   .map(m->m.getUser().getId()).distinct().filter(presence::isOnline).count();
  data.put("onlineMembers",onlineMembers);
  return ApiResponse.ok(data);
 }
}
