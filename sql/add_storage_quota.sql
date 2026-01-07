-- 添加用户存储容量配额字段
-- 默认 10GB = 10737418240 字节

ALTER TABLE sys_user 
ADD COLUMN storage_quota BIGINT NOT NULL DEFAULT 10737418240 COMMENT '存储配额（字节），默认10GB';

-- 为现有用户设置默认配额
UPDATE sys_user SET storage_quota = 10737418240 WHERE storage_quota IS NULL OR storage_quota = 0;

-- 查看结果
SELECT id, username, storage_quota, ROUND(storage_quota/1024/1024/1024, 2) as quota_gb FROM sys_user;
