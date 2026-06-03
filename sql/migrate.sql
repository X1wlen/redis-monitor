-- 已有库升级：为 slow_log 增加 threshold 字段
USE easy_monitor;

-- 若列已存在会报错，可忽略
ALTER TABLE slow_log
    ADD COLUMN threshold INT NOT NULL DEFAULT 1000 COMMENT '触发时阈值(ms)' AFTER duration;
