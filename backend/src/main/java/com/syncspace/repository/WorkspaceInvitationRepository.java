package com.syncspace.repository;
import com.syncspace.entity.WorkspaceInvitation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface WorkspaceInvitationRepository extends JpaRepository<WorkspaceInvitation,Long> { Optional<WorkspaceInvitation> findByInvitationTokenHash(String hash); }
