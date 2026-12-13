CREATE TABLE users (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,
 full_name VARCHAR(120) NOT NULL,
 email VARCHAR(180) NOT NULL UNIQUE,
 password_hash VARCHAR(255) NOT NULL,
 avatar_url VARCHAR(500),
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE workspaces (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,
 name VARCHAR(160) NOT NULL,
 description TEXT,
 owner_id BIGINT NOT NULL,
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
 CONSTRAINT fk_workspace_owner FOREIGN KEY (owner_id) REFERENCES users(id)
);
CREATE INDEX idx_workspaces_owner ON workspaces(owner_id);

CREATE TABLE workspace_members (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,
 workspace_id BIGINT NOT NULL,
 user_id BIGINT NOT NULL,
 role VARCHAR(20) NOT NULL,
 joined_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 CONSTRAINT uq_workspace_user UNIQUE (workspace_id, user_id),
 CONSTRAINT fk_member_workspace FOREIGN KEY (workspace_id) REFERENCES workspaces(id) ON DELETE CASCADE,
 CONSTRAINT fk_member_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE workspace_invitations (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,
 workspace_id BIGINT NOT NULL,
 invited_email VARCHAR(180) NOT NULL,
 invitation_token_hash VARCHAR(255) NOT NULL,
 role VARCHAR(20) NOT NULL,
 invited_by BIGINT NOT NULL,
 expires_at TIMESTAMP NOT NULL,
 accepted_at TIMESTAMP NULL,
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 CONSTRAINT fk_invitation_workspace FOREIGN KEY (workspace_id) REFERENCES workspaces(id) ON DELETE CASCADE,
 CONSTRAINT fk_invitation_inviter FOREIGN KEY (invited_by) REFERENCES users(id)
);
CREATE INDEX idx_invitations_email ON workspace_invitations(invited_email);

CREATE TABLE board_cards (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,
 workspace_id BIGINT NOT NULL,
 title VARCHAR(200) NOT NULL,
 description TEXT,
 status VARCHAR(30) NOT NULL,
 priority VARCHAR(20) NOT NULL,
 assignee_id BIGINT NULL,
 created_by BIGINT NOT NULL,
 position INT NOT NULL DEFAULT 0,
 version INT NOT NULL DEFAULT 0,
 due_date TIMESTAMP NULL,
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
 CONSTRAINT fk_card_workspace FOREIGN KEY (workspace_id) REFERENCES workspaces(id) ON DELETE CASCADE,
 CONSTRAINT fk_card_assignee FOREIGN KEY (assignee_id) REFERENCES users(id) ON DELETE SET NULL,
 CONSTRAINT fk_card_creator FOREIGN KEY (created_by) REFERENCES users(id)
);
CREATE INDEX idx_cards_workspace_status ON board_cards(workspace_id, status);

CREATE TABLE card_comments (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,
 card_id BIGINT NOT NULL,
 user_id BIGINT NOT NULL,
 comment TEXT NOT NULL,
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 CONSTRAINT fk_comment_card FOREIGN KEY (card_id) REFERENCES board_cards(id) ON DELETE CASCADE,
 CONSTRAINT fk_comment_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE chat_messages (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,
 workspace_id BIGINT NOT NULL,
 sender_id BIGINT NOT NULL,
 message TEXT NOT NULL,
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 CONSTRAINT fk_chat_workspace FOREIGN KEY (workspace_id) REFERENCES workspaces(id) ON DELETE CASCADE,
 CONSTRAINT fk_chat_sender FOREIGN KEY (sender_id) REFERENCES users(id)
);
CREATE INDEX idx_chat_workspace_created ON chat_messages(workspace_id, created_at);

CREATE TABLE activity_logs (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,
 workspace_id BIGINT NOT NULL,
 actor_id BIGINT NOT NULL,
 action_type VARCHAR(50) NOT NULL,
 entity_type VARCHAR(50),
 entity_id BIGINT,
 metadata_json TEXT,
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 CONSTRAINT fk_activity_workspace FOREIGN KEY (workspace_id) REFERENCES workspaces(id) ON DELETE CASCADE,
 CONSTRAINT fk_activity_actor FOREIGN KEY (actor_id) REFERENCES users(id)
);

CREATE TABLE notifications (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,
 recipient_id BIGINT NOT NULL,
 workspace_id BIGINT NULL,
 type VARCHAR(50) NOT NULL,
 title VARCHAR(200) NOT NULL,
 message VARCHAR(1000) NOT NULL,
 read_at TIMESTAMP NULL,
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 CONSTRAINT fk_notification_recipient FOREIGN KEY (recipient_id) REFERENCES users(id) ON DELETE CASCADE,
 CONSTRAINT fk_notification_workspace FOREIGN KEY (workspace_id) REFERENCES workspaces(id) ON DELETE CASCADE
);
CREATE INDEX idx_notifications_recipient ON notifications(recipient_id, read_at);
