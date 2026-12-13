package com.syncspace.repository;
import com.syncspace.entity.WorkspaceMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List; import java.util.Optional;
public interface WorkspaceMemberRepository extends JpaRepository<WorkspaceMember,Long> {
 Optional<WorkspaceMember> findByWorkspaceIdAndUserId(Long workspaceId,Long userId);
 List<WorkspaceMember> findByWorkspaceId(Long workspaceId);
 List<WorkspaceMember> findByUserId(Long userId);
 long countByUserId(Long userId);
 @Query("select count(m) from WorkspaceMember m where m.workspace.id in (select mine.workspace.id from WorkspaceMember mine where mine.user.id=:userId)")
 long countMembersInWorkspacesOfUser(@Param("userId") Long userId);
}
