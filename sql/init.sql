-- Easy Monitor 数据库初始化脚本

CREATE DATABASE IF NOT EXISTS easy_monitor DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE easy_monitor;

-- 慢接口日志表
CREATE TABLE IF NOT EXISTS slow_log (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    path        VARCHAR(255) NOT NULL COMMENT '请求路径',
    method      VARCHAR(16)  NOT NULL COMMENT 'HTTP 方法',
    duration    INT          NOT NULL COMMENT '耗时(ms)',
    threshold   INT          NOT NULL COMMENT '触发时阈值(ms)',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '记录时间',
    INDEX idx_create_time (create_time),
    INDEX idx_path (path)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='慢接口日志';

-- 动态配置表
CREATE TABLE IF NOT EXISTS config (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    config_key   VARCHAR(64)  NOT NULL UNIQUE COMMENT '配置键',
    config_value VARCHAR(255) NOT NULL COMMENT '配置值',
    description  VARCHAR(255) DEFAULT NULL COMMENT '说明'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置';

-- 默认慢接口阈值 1000ms
INSERT INTO config (config_key, config_value, description)
VALUES ('slow_threshold_ms', '1000', '慢接口判定阈值(毫秒)')
ON DUPLICATE KEY UPDATE config_value = VALUES(config_value);
