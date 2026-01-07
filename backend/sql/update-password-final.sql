-- Update with freshly generated BCrypt hashes (60 chars each)
UPDATE sys_user SET password = '$2a$10$smtWveB.nETdGziPAxkPCOXlGXljY5tBogJ7ieORs6wyeImEh7yc6' WHERE username = 'admin';
UPDATE sys_user SET password = '$2a$10$l3Gw8bCw//g9P6YPipcsyui3p9XCfYJUrhAN0U320Dkso2eWH6IKy' WHERE username = 'user';
