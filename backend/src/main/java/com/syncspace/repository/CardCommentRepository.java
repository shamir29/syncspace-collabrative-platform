package com.syncspace.repository;
import com.syncspace.entity.CardComment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface CardCommentRepository extends JpaRepository<CardComment,Long> { List<CardComment> findByCardIdOrderByCreatedAtAsc(Long cardId); }
