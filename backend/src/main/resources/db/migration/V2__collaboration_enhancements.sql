ALTER TABLE chat_messages ADD COLUMN edited_at TIMESTAMP NULL;
ALTER TABLE chat_messages ADD COLUMN deleted_at TIMESTAMP NULL;
ALTER TABLE chat_messages ADD COLUMN reply_to_id BIGINT NULL;
ALTER TABLE chat_messages ADD CONSTRAINT fk_chat_reply FOREIGN KEY (reply_to_id) REFERENCES chat_messages(id) ON DELETE SET NULL;

CREATE TABLE message_read_receipts (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,
 message_id BIGINT NOT NULL,
 user_id BIGINT NOT NULL,
 read_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 CONSTRAINT uq_message_user UNIQUE (message_id, user_id),
 CONSTRAINT fk_receipt_message FOREIGN KEY (message_id) REFERENCES chat_messages(id) ON DELETE CASCADE,
 CONSTRAINT fk_receipt_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE task_mentions (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,
 card_id BIGINT NOT NULL,
 mentioned_user_id BIGINT NOT NULL,
 source_type VARCHAR(30) NOT NULL,
 source_id BIGINT,
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 CONSTRAINT fk_mention_card FOREIGN KEY (card_id) REFERENCES board_cards(id) ON DELETE CASCADE,
 CONSTRAINT fk_mention_user FOREIGN KEY (mentioned_user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE card_attachments (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,
 card_id BIGINT NOT NULL,
 uploaded_by BIGINT NOT NULL,
 file_name VARCHAR(255) NOT NULL,
 storage_key VARCHAR(500) NOT NULL,
 content_type VARCHAR(120),
 file_size BIGINT,
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 CONSTRAINT fk_attachment_card FOREIGN KEY (card_id) REFERENCES board_cards(id) ON DELETE CASCADE,
 CONSTRAINT fk_attachment_user FOREIGN KEY (uploaded_by) REFERENCES users(id)
);
