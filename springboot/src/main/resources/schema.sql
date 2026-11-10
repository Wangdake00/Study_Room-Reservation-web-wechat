-- =============================================
-- 校园自习室预约系统 数据库初始化脚本（V2 改造版）
-- 对照《需求分析说明书》V1.2：时段管理、每日限额、扫码签到、
-- 违规记录与限制、站内消息、使用率统计
-- 说明：若存在旧版数据库，请先执行 DROP DATABASE study_room; 再运行本文件
-- =============================================

CREATE DATABASE IF NOT EXISTS study_room DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE study_room;

-- 用户表（username 存学号；restricted_until 违规限制预约截止日期）
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    real_name VARCHAR(50),
    role VARCHAR(20) NOT NULL DEFAULT 'USER',
    restricted_until DATE NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    INDEX idx_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 自习室房间表
CREATE TABLE IF NOT EXISTS rooms (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    room_id VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    total_seats INT NOT NULL DEFAULT 40,
    description VARCHAR(500),
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    INDEX idx_room_id (room_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 座位表
CREATE TABLE IF NOT EXISTS seats (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    seat_number VARCHAR(20) NOT NULL,
    room_id BIGINT NOT NULL,
    table_num INT,
    side VARCHAR(10),
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    INDEX idx_room_id (room_id),
    FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 可预约时段表（FR-09 管理端设置可预约时段）
CREATE TABLE IF NOT EXISTS time_slots (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    slot_name VARCHAR(50) NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 预约记录表
-- status: confirmed(待签到) / checked_in(已签到) / checked_out(已签退)
--         / cancelled(已取消) / violated(已违规)
-- slot_id 关联时段；time_range 为时段文本快照；checkin_deadline 签到截止时刻
-- remind_sent 到期提醒已发送标记（FR-07）；violation 列为 V1 遗留已弃用，由 violated 状态取代
CREATE TABLE IF NOT EXISTS reservations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    room_id BIGINT NOT NULL,
    seat_id BIGINT NOT NULL,
    slot_id BIGINT NULL,
    date DATE NOT NULL,
    time_range VARCHAR(200) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'confirmed',
    checkin_deadline DATETIME NULL,
    check_in_time DATETIME,
    check_out_time DATETIME,
    remind_sent BOOLEAN NOT NULL DEFAULT FALSE,
    violation BOOLEAN DEFAULT FALSE,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    INDEX idx_user_id (user_id),
    INDEX idx_room_id (room_id),
    INDEX idx_seat_id (seat_id),
    INDEX idx_date (date),
    INDEX idx_status (status),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE CASCADE,
    FOREIGN KEY (seat_id) REFERENCES seats(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 违规记录表（FR-11 违规自动标记与处理 / FR-14 恶意占座预警）
-- type: NO_SHOW(超时未签到) / OCCUPY(恶意占座)
-- action: WARN(警告) / RESTRICT(限制预约N天)
-- status: PENDING(待处理) / PROCESSED(已处理)
CREATE TABLE IF NOT EXISTS violation_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    reservation_id BIGINT NULL,
    type VARCHAR(20) NOT NULL,
    description VARCHAR(200) NOT NULL,
    action VARCHAR(20) NOT NULL DEFAULT 'WARN',
    restrict_days INT NULL,
    restrict_until DATE NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_at DATETIME NOT NULL,
    processed_at DATETIME NULL,
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 站内消息表（FR-07 到期提醒 / FR-16 事件通知）
-- type: RESERVE / CANCEL / CHECKIN_REMIND / VIOLATION / SYSTEM
CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    title VARCHAR(100) NOT NULL,
    content VARCHAR(500) NOT NULL,
    type VARCHAR(20) NOT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL,
    INDEX idx_user_id (user_id),
    INDEX idx_is_read (is_read),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 系统配置表（FR-10 每日限额等可配置参数）
CREATE TABLE IF NOT EXISTS app_configs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    config_key VARCHAR(50) NOT NULL UNIQUE,
    config_value VARCHAR(200) NOT NULL,
    description VARCHAR(200),
    INDEX idx_config_key (config_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============ V1 遗留表（积分系统已弃用，仅保留表结构） ============
CREATE TABLE IF NOT EXISTS daily_checkins (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    date DATE NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_date (user_id, date),
    INDEX idx_user_id (user_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS point_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    points INT NOT NULL,
    type VARCHAR(20) NOT NULL,
    description VARCHAR(200) NOT NULL,
    created_at DATETIME NOT NULL,
    INDEX idx_user_id (user_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============ 初始数据 ============

INSERT INTO users (username, password, real_name, role, created_at, updated_at) VALUES
('admin', 'admin123', '系统管理员', 'ADMIN', NOW(), NOW()),
('20250001', '123456', '张三', 'USER', NOW(), NOW()),
('20250002', '123456', '李四', 'USER', NOW(), NOW());

INSERT INTO time_slots (slot_name, start_time, end_time, enabled, created_at, updated_at) VALUES
('08:00-10:00', '08:00:00', '10:00:00', TRUE, NOW(), NOW()),
('10:00-12:00', '10:00:00', '12:00:00', TRUE, NOW(), NOW()),
('13:00-15:00', '13:00:00', '15:00:00', TRUE, NOW(), NOW()),
('15:00-17:00', '15:00:00', '17:00:00', TRUE, NOW(), NOW()),
('18:00-21:00', '18:00:00', '21:00:00', TRUE, NOW(), NOW());

INSERT INTO app_configs (config_key, config_value, description) VALUES
('daily_limit', '2', '每人每日预约次数上限（FR-10）'),
('checkin_deadline_minutes', '15', '预约时段开始后允许签到的宽限分钟数（FR-06）'),
('occupy_alert_threshold', '3', '触发恶意占座预警的累计违规次数阈值（FR-14）'),
('restrict_max_days', '7', '违规限制预约的最大天数（FR-11）');

INSERT INTO rooms (room_id, name, total_seats, description, created_at, updated_at) VALUES
('roomA', '自习室A', 40, '安静舒适的自习环境', NOW(), NOW()),
('roomB', '自习室B', 40, '宽敞明亮的学习空间', NOW(), NOW());

INSERT INTO seats (seat_number, room_id, table_num, side, enabled, created_at, updated_at) VALUES
('1', 1, 1, 'top', TRUE, NOW(), NOW()),
('2', 1, 1, 'top', TRUE, NOW(), NOW()),
('3', 1, 1, 'top', TRUE, NOW(), NOW()),
('4', 1, 1, 'top', TRUE, NOW(), NOW()),
('5', 1, 1, 'bottom', TRUE, NOW(), NOW()),
('6', 1, 1, 'bottom', TRUE, NOW(), NOW()),
('7', 1, 1, 'bottom', TRUE, NOW(), NOW()),
('8', 1, 1, 'bottom', TRUE, NOW(), NOW()),
('9', 1, 2, 'top', TRUE, NOW(), NOW()),
('10', 1, 2, 'top', TRUE, NOW(), NOW()),
('11', 1, 2, 'top', TRUE, NOW(), NOW()),
('12', 1, 2, 'top', TRUE, NOW(), NOW()),
('13', 1, 2, 'bottom', TRUE, NOW(), NOW()),
('14', 1, 2, 'bottom', TRUE, NOW(), NOW()),
('15', 1, 2, 'bottom', TRUE, NOW(), NOW()),
('16', 1, 2, 'bottom', TRUE, NOW(), NOW()),
('17', 1, 3, 'top', TRUE, NOW(), NOW()),
('18', 1, 3, 'top', TRUE, NOW(), NOW()),
('19', 1, 3, 'top', TRUE, NOW(), NOW()),
('20', 1, 3, 'top', TRUE, NOW(), NOW()),
('21', 1, 3, 'bottom', TRUE, NOW(), NOW()),
('22', 1, 3, 'bottom', TRUE, NOW(), NOW()),
('23', 1, 3, 'bottom', TRUE, NOW(), NOW()),
('24', 1, 3, 'bottom', TRUE, NOW(), NOW()),
('25', 1, 4, 'top', TRUE, NOW(), NOW()),
('26', 1, 4, 'top', TRUE, NOW(), NOW()),
('27', 1, 4, 'top', TRUE, NOW(), NOW()),
('28', 1, 4, 'top', TRUE, NOW(), NOW()),
('29', 1, 4, 'bottom', TRUE, NOW(), NOW()),
('30', 1, 4, 'bottom', TRUE, NOW(), NOW()),
('31', 1, 4, 'bottom', TRUE, NOW(), NOW()),
('32', 1, 4, 'bottom', TRUE, NOW(), NOW()),
('33', 1, 5, 'top', TRUE, NOW(), NOW()),
('34', 1, 5, 'top', TRUE, NOW(), NOW()),
('35', 1, 5, 'top', TRUE, NOW(), NOW()),
('36', 1, 5, 'top', TRUE, NOW(), NOW()),
('37', 1, 5, 'bottom', TRUE, NOW(), NOW()),
('38', 1, 5, 'bottom', TRUE, NOW(), NOW()),
('39', 1, 5, 'bottom', TRUE, NOW(), NOW()),
('40', 1, 5, 'bottom', TRUE, NOW(), NOW()),
('1', 2, 1, 'top', TRUE, NOW(), NOW()),
('2', 2, 1, 'top', TRUE, NOW(), NOW()),
('3', 2, 1, 'top', TRUE, NOW(), NOW()),
('4', 2, 1, 'top', TRUE, NOW(), NOW()),
('5', 2, 1, 'bottom', TRUE, NOW(), NOW()),
('6', 2, 1, 'bottom', TRUE, NOW(), NOW()),
('7', 2, 1, 'bottom', TRUE, NOW(), NOW()),
('8', 2, 1, 'bottom', TRUE, NOW(), NOW()),
('9', 2, 2, 'top', TRUE, NOW(), NOW()),
('10', 2, 2, 'top', TRUE, NOW(), NOW()),
('11', 2, 2, 'top', TRUE, NOW(), NOW()),
('12', 2, 2, 'top', TRUE, NOW(), NOW()),
('13', 2, 2, 'bottom', TRUE, NOW(), NOW()),
('14', 2, 2, 'bottom', TRUE, NOW(), NOW()),
('15', 2, 2, 'bottom', TRUE, NOW(), NOW()),
('16', 2, 2, 'bottom', TRUE, NOW(), NOW()),
('17', 2, 3, 'top', TRUE, NOW(), NOW()),
('18', 2, 3, 'top', TRUE, NOW(), NOW()),
('19', 2, 3, 'top', TRUE, NOW(), NOW()),
('20', 2, 3, 'top', TRUE, NOW(), NOW()),
('21', 2, 3, 'bottom', TRUE, NOW(), NOW()),
('22', 2, 3, 'bottom', TRUE, NOW(), NOW()),
('23', 2, 3, 'bottom', TRUE, NOW(), NOW()),
('24', 2, 3, 'bottom', TRUE, NOW(), NOW()),
('25', 2, 4, 'top', TRUE, NOW(), NOW()),
('26', 2, 4, 'top', TRUE, NOW(), NOW()),
('27', 2, 4, 'top', TRUE, NOW(), NOW()),
('28', 2, 4, 'top', TRUE, NOW(), NOW()),
('29', 2, 4, 'bottom', TRUE, NOW(), NOW()),
('30', 2, 4, 'bottom', TRUE, NOW(), NOW()),
('31', 2, 4, 'bottom', TRUE, NOW(), NOW()),
('32', 2, 4, 'bottom', TRUE, NOW(), NOW()),
('33', 2, 5, 'top', TRUE, NOW(), NOW()),
('34', 2, 5, 'top', TRUE, NOW(), NOW()),
('35', 2, 5, 'top', TRUE, NOW(), NOW()),
('36', 2, 5, 'top', TRUE, NOW(), NOW()),
('37', 2, 5, 'bottom', TRUE, NOW(), NOW()),
('38', 2, 5, 'bottom', TRUE, NOW(), NOW()),
('39', 2, 5, 'bottom', TRUE, NOW(), NOW()),
('40', 2, 5, 'bottom', TRUE, NOW(), NOW());
