package com.syncspace.repository;
import com.syncspace.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
public interface ChatMessageRepository extends JpaRepository<ChatMessage,Long> {
 List<ChatMessage> findTop100ByWorkspaceIdOrderByCreatedAtDesc(Long workspaceId);
 Page<ChatMessage> findByWorkspaceId(Long workspaceId, Pageable pageable);
 @Query("select count(m) from ChatMessage m where m.workspace.id=:workspaceId and m.sender.id<>:userId and m.deletedAt is null and not exists (select r.id from MessageReadReceipt r where r.message.id=m.id and r.user.id=:userId)")
 long countUnread(@Param("workspaceId") Long workspaceId,@Param("userId") Long userId);
}
