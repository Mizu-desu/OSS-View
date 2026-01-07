CREATE DATABASE IF NOT EXISTS OSS DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE OSS;

CREATE TABLE IF NOT EXISTS `sys_user` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT,
  `username` VARCHAR(50) NOT NULL,
  `password` VARCHAR(255) NOT NULL,
  `email` VARCHAR(100) DEFAULT NULL,
  `phone` VARCHAR(20) DEFAULT NULL,
  `role` VARCHAR(20) NOT NULL DEFAULT 'user',
  `status` TINYINT(1) NOT NULL DEFAULT 1,
  `avatar` VARCHAR(255) DEFAULT NULL,
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `file_metadata` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT,
  `file_id` VARCHAR(64) NOT NULL,
  `file_name` VARCHAR(255) NOT NULL,
  `file_size` BIGINT(20) NOT NULL,
  `file_type` VARCHAR(100) DEFAULT NULL,
  `file_ext` VARCHAR(20) DEFAULT NULL,
  `file_hash` VARCHAR(128) NOT NULL,
  `storage_path` VARCHAR(500) NOT NULL,
  `storage_node` VARCHAR(50) DEFAULT NULL,
  `user_id` BIGINT(20) NOT NULL,
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0,
  `upload_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_file_id` (`file_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_file_hash` (`file_hash`),
  KEY `idx_upload_time` (`upload_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `file_share` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT,
  `share_code` VARCHAR(32) NOT NULL,
  `file_id` BIGINT(20) NOT NULL,
  `user_id` BIGINT(20) NOT NULL,
  `expire_time` DATETIME DEFAULT NULL,
  `access_count` INT(11) NOT NULL DEFAULT 0,
  `max_access_count` INT(11) DEFAULT NULL,
  `password` VARCHAR(20) DEFAULT NULL,
  `status` TINYINT(1) NOT NULL DEFAULT 1,
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_share_code` (`share_code`),
  KEY `idx_file_id` (`file_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO `sys_user` (`id`, `username`, `password`, `email`, `role`, `status`) VALUES
(1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iEDAWR6', 'admin@example.com', 'admin', 1),
(2, 'user', '$2a$10$oE39aG10kB/rFu2vQeCJTu637uJhv9JlQNbbH9eMG0/aCPMRi5oGi', 'user@example.com', 'user', 1);
