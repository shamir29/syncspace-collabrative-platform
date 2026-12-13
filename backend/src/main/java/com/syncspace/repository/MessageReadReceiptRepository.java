package com.syncspace.repository;
import com.syncspace.entity.MessageReadReceipt;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface MessageReadReceiptRepository extends JpaRepository<MessageReadReceipt,Long> {
 boolean existsByMessageIdAndUserId(Long messageId,Long userId);
 List<MessageReadReceipt> findByMessageIdOrderByReadAtAsc(Long messageId);
}
