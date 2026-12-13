package com.syncspace.repository;
import com.syncspace.entity.ActivityLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ActivityLogRepository extends JpaRepository<ActivityLog,Long> { List<ActivityLog> findTop100ByWorkspaceIdOrderByCreatedAtDesc(Long workspaceId); }
