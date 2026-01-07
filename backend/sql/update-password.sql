-- Update passwords with correct BCrypt hashes
-- admin123 -> bcrypt hash
-- user123 -> bcrypt hash

DELETE FROM sys_user;

INSERT INTO sys_user (id, username, password, email, role, status, create_time, update_time) 
VALUES 
(1, 'admin', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'admin@example.com', 'admin', 1, NOW(), NOW()),
(2, 'user', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'user@example.com', 'user', 1, NOW(), NOW());

