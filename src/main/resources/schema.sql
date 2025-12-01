CREATE DATABASE IF NOT EXISTS career_coach DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE career_coach;

CREATE TABLE IF NOT EXISTS booking_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '自增主键',
    cal_booking_id VARCHAR(255) NOT NULL UNIQUE COMMENT 'Cal.com预约唯一ID(uid)',
    user_id VARCHAR(100) NOT NULL COMMENT '用户ID(业务系统提供)',
    user_name VARCHAR(255) NOT NULL COMMENT '用户姓名',
    user_email VARCHAR(255) NOT NULL COMMENT '用户邮箱',
    coach_name VARCHAR(255) NOT NULL COMMENT '导师姓名',
    coach_email VARCHAR(255) NOT NULL COMMENT '导师邮箱',
    start_time DATETIME NOT NULL COMMENT '预约开始时间(UTC)',
    end_time DATETIME NOT NULL COMMENT '预约结束时间(UTC)',
    status ENUM('PENDING', 'BOOKING_CREATED', 'BOOKING_CANCELLED', 'MEETING_ENDED', 'NO_SHOW')
        NOT NULL DEFAULT 'PENDING' COMMENT '预约状态',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '记录创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '记录更新时间',
    INDEX idx_user_id (user_id) COMMENT '用户ID索引,优化查询性能',
    INDEX idx_start_time (start_time) COMMENT '预约时间索引,优化排序查询'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='预约记录表';
